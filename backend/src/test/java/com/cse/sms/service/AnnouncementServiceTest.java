package com.cse.sms.service;

import com.cse.sms.dto.AnnouncementRequest;
import com.cse.sms.dto.AnnouncementResponse;
import com.cse.sms.entity.Announcement;
import com.cse.sms.entity.AnnouncementStatus;
import com.cse.sms.entity.AnnouncementTarget;
import com.cse.sms.entity.Role;
import com.cse.sms.entity.Student;
import com.cse.sms.entity.User;
import com.cse.sms.exception.ForbiddenException;
import com.cse.sms.mapper.AnnouncementMapper;
import com.cse.sms.repository.AnnouncementRepository;
import com.cse.sms.repository.CourseRepository;
import com.cse.sms.repository.StudentRepository;
import com.cse.sms.repository.TeacherSubjectRepository;
import com.cse.sms.repository.UserRepository;
import com.cse.sms.security.CustomUserDetails;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Tests role filtering and admin-only writes for announcements. */
@ExtendWith(MockitoExtension.class)
class AnnouncementServiceTest {

    @Mock
    private AnnouncementRepository announcementRepository;

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private TeacherSubjectRepository teacherSubjectRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private AnnouncementMapper mapper;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private AnnouncementService service;

    @Test
    void adminCanPublishAndTargetedUsersAreNotified() {
        AnnouncementRequest request = request();
        Announcement announcement = new Announcement();
        announcement.setId(11L);
        announcement.setTitle("Hello");
        announcement.setStatus(AnnouncementStatus.PUBLISHED);
        announcement.setTargetRole(AnnouncementTarget.ALL);

        when(mapper.toEntity(eq(request), any(), any())).thenReturn(announcement);
        when(userRepository.findById(7L)).thenReturn(Optional.of(new User()));
        when(announcementRepository.save(announcement)).thenReturn(announcement);
        when(mapper.toResponse(announcement)).thenReturn(AnnouncementResponse.builder().id(11L).build());

        assertEquals(11L, service.create(request, principal(Role.ADMIN, null)).getId());
        verify(notificationService).notifyRoles(
                eq(Set.of(Role.ADMIN, Role.TEACHER, Role.STUDENT)),
                eq("ANNOUNCEMENT"), anyString(), anyString(), eq(11L)
        );
    }

    @Test
    void studentCannotCreateAnnouncement() {
        assertThrows(
                ForbiddenException.class,
                () -> service.create(request(), principal(Role.STUDENT, 5L))
        );
        verify(announcementRepository, never()).save(any());
    }

    @Test
    void studentCannotReadDraftAnnouncement() {
        Announcement draft = new Announcement();
        draft.setId(11L);
        draft.setStatus(AnnouncementStatus.DRAFT);
        draft.setTargetRole(AnnouncementTarget.ALL);
        when(announcementRepository.findById(11L)).thenReturn(Optional.of(draft));

        assertThrows(
                ForbiddenException.class,
                () -> service.getById(11L, principal(Role.STUDENT, 5L))
        );
    }

    @Test
    void studentSearchOnlyAsksForPublishedStudentTargetedPosts() {
        when(announcementRepository.findVisible(
                eq(AnnouncementStatus.PUBLISHED),
                any(),
                eq(AnnouncementTarget.ALL),
                eq(AnnouncementTarget.STUDENT),
                anyList(),
                eq((String) null),
                any(Pageable.class)
        )).thenReturn(Page.empty());

        assertEquals(0, service.search(
                null, 0, 10, "publishedAt", "desc", null, principal(Role.STUDENT, 5L)
        ).getTotalElements());
    }

    private AnnouncementRequest request() {
        AnnouncementRequest request = new AnnouncementRequest();
        request.setTitle("Hello");
        request.setContent("Body");
        request.setTargetRole(AnnouncementTarget.ALL);
        request.setStatus(AnnouncementStatus.PUBLISHED);
        return request;
    }

    private CustomUserDetails principal(Role role, Long studentId) {
        User user = new User();
        user.setId(7L);
        user.setEmail("user@example.com");
        user.setPasswordHash("unused");
        user.setRole(role);
        user.setEnabled(true);
        if (studentId != null) {
            Student student = new Student();
            student.setId(studentId);
            user.setStudent(student);
        }
        return new CustomUserDetails(user);
    }
}
