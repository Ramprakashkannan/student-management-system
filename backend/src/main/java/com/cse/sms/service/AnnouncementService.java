package com.cse.sms.service;

import com.cse.sms.dto.AnnouncementRequest;
import com.cse.sms.dto.AnnouncementResponse;
import com.cse.sms.dto.PageResponse;
import com.cse.sms.entity.Announcement;
import com.cse.sms.entity.AnnouncementStatus;
import com.cse.sms.entity.AnnouncementTarget;
import com.cse.sms.entity.Course;
import com.cse.sms.entity.Role;
import com.cse.sms.entity.Student;
import com.cse.sms.exception.BadRequestException;
import com.cse.sms.exception.ForbiddenException;
import com.cse.sms.exception.ResourceNotFoundException;
import com.cse.sms.exception.UnauthorizedException;
import com.cse.sms.mapper.AnnouncementMapper;
import com.cse.sms.repository.AnnouncementRepository;
import com.cse.sms.repository.CourseRepository;
import com.cse.sms.repository.StudentRepository;
import com.cse.sms.repository.TeacherSubjectRepository;
import com.cse.sms.repository.UserRepository;
import com.cse.sms.security.CustomUserDetails;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Announcement CRUD with role, status, date and course visibility rules. */
@Service
@Transactional
public class AnnouncementService {

    private static final Set<String> SORT_FIELDS = Set.of(
            "id", "title", "targetRole", "status", "publishedAt", "expiresAt", "createdAt"
    );

    private final AnnouncementRepository announcementRepository;
    private final CourseRepository courseRepository;
    private final StudentRepository studentRepository;
    private final TeacherSubjectRepository teacherSubjectRepository;
    private final UserRepository userRepository;
    private final AnnouncementMapper mapper;
    private final NotificationService notificationService;

    public AnnouncementService(
            AnnouncementRepository announcementRepository,
            CourseRepository courseRepository,
            StudentRepository studentRepository,
            TeacherSubjectRepository teacherSubjectRepository,
            UserRepository userRepository,
            AnnouncementMapper mapper,
            NotificationService notificationService
    ) {
        this.announcementRepository = announcementRepository;
        this.courseRepository = courseRepository;
        this.studentRepository = studentRepository;
        this.teacherSubjectRepository = teacherSubjectRepository;
        this.userRepository = userRepository;
        this.mapper = mapper;
        this.notificationService = notificationService;
    }

    @Transactional(readOnly = true)
    public PageResponse<AnnouncementResponse> search(
            String search, int page, int size, String sortBy, String direction,
            Long courseId, CustomUserDetails principal
    ) {
        Pageable pageable = pageable(page, size, sortBy, direction);

        if (isAdmin(principal)) {
            return PageResponse.from(
                    announcementRepository.searchAll(search, courseId, pageable).map(mapper::toResponse)
            );
        }

        if (principal == null || principal.getRole() == null) {
            throw new UnauthorizedException("Sign in to read announcements");
        }

        return PageResponse.from(announcementRepository.findVisible(
                AnnouncementStatus.PUBLISHED,
                LocalDateTime.now(),
                AnnouncementTarget.ALL,
                targetForRole(principal.getRole()),
                allowedCourseIds(principal),
                search,
                pageable
        ).map(mapper::toResponse));
    }

    @Transactional(readOnly = true)
    public AnnouncementResponse getById(Long id, CustomUserDetails principal) {
        Announcement announcement = findAnnouncement(id);
        if (!isAdmin(principal) && !isVisible(announcement, principal)) {
            throw new ForbiddenException("This announcement is not available to you");
        }
        return mapper.toResponse(announcement);
    }

    public AnnouncementResponse create(AnnouncementRequest request, CustomUserDetails principal) {
        requireAdmin(principal);
        validateDates(request);

        LocalDateTime now = LocalDateTime.now();
        if (request.getStatus() == AnnouncementStatus.PUBLISHED && request.getPublishedAt() == null) {
            request.setPublishedAt(now);
        }

        Announcement announcement = announcementRepository.save(mapper.toEntity(
                request,
                findCourse(request.getCourseId()),
                findCurrentUser(principal)
        ));
        notifyIfPublished(announcement);
        return mapper.toResponse(announcement);
    }

    public AnnouncementResponse update(Long id, AnnouncementRequest request, CustomUserDetails principal) {
        requireAdmin(principal);
        validateDates(request);

        Announcement announcement = findAnnouncement(id);
        if (request.getPublishedAt() == null && announcement.getPublishedAt() == null
                && request.getStatus() == AnnouncementStatus.PUBLISHED) {
            request.setPublishedAt(LocalDateTime.now());
        }

        // Keep the original author even when another admin edits the post.
        mapper.updateEntity(announcement, request, findCourse(request.getCourseId()), announcement.getCreatedBy());
        Announcement saved = announcementRepository.save(announcement);
        notifyIfPublished(saved);
        return mapper.toResponse(saved);
    }

    public void delete(Long id, CustomUserDetails principal) {
        requireAdmin(principal);
        announcementRepository.delete(findAnnouncement(id));
    }

    private void validateDates(AnnouncementRequest request) {
        if (request.getPublishedAt() != null && request.getExpiresAt() != null
                && request.getExpiresAt().isBefore(request.getPublishedAt())) {
            throw new BadRequestException("Expiry must be after the publish date");
        }
    }

    private void notifyIfPublished(Announcement announcement) {
        if (announcement.getStatus() != AnnouncementStatus.PUBLISHED) {
            return;
        }
        Set<Role> roles = announcement.getTargetRole() == AnnouncementTarget.ALL
                ? EnumSet.of(Role.ADMIN, Role.TEACHER, Role.STUDENT)
                : Set.of(Role.valueOf(announcement.getTargetRole().name()));

        String message = "Announcement: " + announcement.getTitle();
        if (announcement.getCourse() != null) {
            message += " (" + announcement.getCourse().getName() + ")";
        }
        notificationService.notifyRoles(
                roles, "ANNOUNCEMENT", "New announcement", message, announcement.getId()
        );
    }

    private Pageable pageable(int page, int size, String sortBy, String direction) {
        Sort.Direction sortDirection = "desc".equalsIgnoreCase(direction)
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;
        String field = sortBy != null && SORT_FIELDS.contains(sortBy) ? sortBy : "publishedAt";
        return PageRequest.of(Math.max(page, 0), Math.max(size, 1), Sort.by(sortDirection, field));
    }

    private boolean isVisible(Announcement announcement, CustomUserDetails principal) {
        if (principal == null || principal.getRole() == null) {
            return false;
        }
        LocalDateTime now = LocalDateTime.now();
        if (announcement.getStatus() != AnnouncementStatus.PUBLISHED) {
            return false;
        }
        if (announcement.getPublishedAt() != null && announcement.getPublishedAt().isAfter(now)) {
            return false;
        }
        if (announcement.getExpiresAt() != null && !announcement.getExpiresAt().isAfter(now)) {
            return false;
        }
        AnnouncementTarget target = announcement.getTargetRole();
        if (target != AnnouncementTarget.ALL && target != targetForRole(principal.getRole())) {
            return false;
        }
        if (announcement.getCourse() != null
                && !allowedCourseIds(principal).contains(announcement.getCourse().getId())) {
            return false;
        }
        return true;
    }

    private AnnouncementTarget targetForRole(Role role) {
        return switch (role) {
            case ADMIN -> AnnouncementTarget.ADMIN;
            case TEACHER -> AnnouncementTarget.TEACHER;
            case STUDENT -> AnnouncementTarget.STUDENT;
        };
    }

    /**
     * Course ids a non-admin may see. A sentinel keeps JPQL "IN" valid when a
     * user has no course or no subject assignments yet.
     */
    private List<Long> allowedCourseIds(CustomUserDetails principal) {
        List<Long> ids;
        if (principal.getRole() == Role.STUDENT && principal.getStudentId() != null) {
            Student student = studentRepository.findById(principal.getStudentId()).orElse(null);
            ids = student != null && student.getCourse() != null
                    ? List.of(student.getCourse().getId())
                    : List.of();
        } else if (principal.getRole() == Role.TEACHER && principal.getTeacherId() != null) {
            ids = teacherSubjectRepository.findByTeacher_Id(principal.getTeacherId()).stream()
                    .filter(assignment -> assignment.getSubject() != null
                            && assignment.getSubject().getCourse() != null)
                    .map(assignment -> assignment.getSubject().getCourse().getId())
                    .distinct()
                    .collect(Collectors.toList());
        } else {
            ids = List.of();
        }
        return ids.isEmpty() ? List.of(-1L) : ids;
    }

    private void requireAdmin(CustomUserDetails principal) {
        if (!isAdmin(principal)) {
            throw new ForbiddenException("Admin role is required");
        }
    }

    private boolean isAdmin(CustomUserDetails principal) {
        return principal != null && principal.getRole() == Role.ADMIN;
    }

    private Course findCourse(Long id) {
        if (id == null) {
            return null;
        }
        return courseRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Course", id));
    }

    private com.cse.sms.entity.User findCurrentUser(CustomUserDetails principal) {
        return userRepository.findById(principal.getId())
                .orElseThrow(() -> new UnauthorizedException("Your account no longer exists"));
    }

    private Announcement findAnnouncement(Long id) {
        return announcementRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Announcement", id));
    }
}
