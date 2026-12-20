package com.cse.sms.service;

import com.cse.sms.dto.CourseRequest;
import com.cse.sms.dto.CourseResponse;
import com.cse.sms.dto.PageResponse;
import com.cse.sms.entity.Course;
import com.cse.sms.exception.DuplicateResourceException;
import com.cse.sms.exception.ResourceNotFoundException;
import com.cse.sms.mapper.CourseMapper;
import com.cse.sms.repository.CourseRepository;
import com.cse.sms.security.AccessControlService;
import com.cse.sms.security.CustomUserDetails;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

/** Course CRUD with admin-only writes and authenticated reads. */
@Service
@Transactional
public class CourseService {

    private static final Set<String> SORT_FIELDS = Set.of(
            "id", "code", "name", "durationYears", "createdAt"
    );

    private final CourseRepository courseRepository;
    private final CourseMapper mapper;
    private final AccessControlService accessControl;

    public CourseService(
            CourseRepository courseRepository,
            CourseMapper mapper,
            AccessControlService accessControl
    ) {
        this.courseRepository = courseRepository;
        this.mapper = mapper;
        this.accessControl = accessControl;
    }

    @Transactional(readOnly = true)
    public PageResponse<CourseResponse> search(
            String search, int page, int size, String sortBy, String direction,
            CustomUserDetails principal
    ) {
        requireAuthenticated(principal);

        Sort.Direction sortDirection = "desc".equalsIgnoreCase(direction)
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;
        String field = sortBy != null && SORT_FIELDS.contains(sortBy) ? sortBy : "id";
        Pageable pageable = PageRequest.of(
                Math.max(page, 0), Math.max(size, 1), Sort.by(sortDirection, field)
        );

        return PageResponse.from(courseRepository.search(search, pageable).map(mapper::toResponse));
    }

    @Transactional(readOnly = true)
    public CourseResponse getById(Long id, CustomUserDetails principal) {
        requireAuthenticated(principal);
        return mapper.toResponse(findCourse(id));
    }

    public CourseResponse create(CourseRequest request, CustomUserDetails principal) {
        accessControl.requireAdmin(principal);

        if (courseRepository.existsByCode(request.getCode())) {
            throw new DuplicateResourceException(
                    "Course with code " + request.getCode() + " already exists"
            );
        }
        return mapper.toResponse(courseRepository.save(mapper.toEntity(request)));
    }

    public CourseResponse update(Long id, CourseRequest request, CustomUserDetails principal) {
        accessControl.requireAdmin(principal);

        Course course = findCourse(id);
        if (!course.getCode().equals(request.getCode())
                && courseRepository.existsByCode(request.getCode())) {
            throw new DuplicateResourceException(
                    "Course with code " + request.getCode() + " already exists"
            );
        }

        mapper.updateEntity(course, request);
        return mapper.toResponse(courseRepository.save(course));
    }

    public void delete(Long id, CustomUserDetails principal) {
        accessControl.requireAdmin(principal);
        courseRepository.delete(findCourse(id));
    }

    private Course findCourse(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Course", id));
    }

    private void requireAuthenticated(CustomUserDetails principal) {
        if (principal == null) {
            throw new com.cse.sms.exception.UnauthorizedException("Authentication is required");
        }
    }
}
