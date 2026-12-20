package com.cse.sms.service;

import com.cse.sms.dto.StudentRequest;
import com.cse.sms.dto.StudentResponse;
import com.cse.sms.entity.Course;
import com.cse.sms.entity.Role;
import com.cse.sms.entity.Student;
import com.cse.sms.entity.User;
import com.cse.sms.exception.DuplicateResourceException;
import com.cse.sms.exception.ForbiddenException;
import com.cse.sms.mapper.StudentMapper;
import com.cse.sms.repository.CourseRepository;
import com.cse.sms.repository.StudentRepository;
import com.cse.sms.security.AccessControlService;
import com.cse.sms.security.CustomUserDetails;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Tests student uniqueness checks, admin writes, and role-aware reads. */
@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private StudentMapper mapper;

    @Mock
    private AccessControlService accessControl;

    @InjectMocks
    private StudentService service;

    @Test
    void createSavesStudentForAdmin() {
        Course course = new Course();
        course.setId(3L);
        Student student = new Student();
        student.setId(1L);
        StudentResponse expected = StudentResponse.builder().id(1L).rollNumber("CSE-001").build();
        StudentRequest request = request();
        CustomUserDetails principal = principal(Role.ADMIN, null);

        when(studentRepository.existsByRollNumber("CSE-001")).thenReturn(false);
        when(studentRepository.existsByEmail("student@example.com")).thenReturn(false);
        when(courseRepository.findById(3L)).thenReturn(Optional.of(course));
        when(mapper.toEntity(request, course)).thenReturn(student);
        when(studentRepository.save(student)).thenReturn(student);
        when(mapper.toResponse(student)).thenReturn(expected);

        StudentResponse result = service.create(request, principal);

        assertEquals(1L, result.getId());
        verify(accessControl).requireAdmin(principal);
        verify(studentRepository).save(student);
    }

    @Test
    void createRejectsDuplicateRollNumber() {
        when(studentRepository.existsByRollNumber("CSE-001")).thenReturn(true);

        assertThrows(
                DuplicateResourceException.class,
                () -> service.create(request(), principal(Role.ADMIN, null))
        );
        verify(studentRepository, never()).save(any());
    }

    @Test
    void nonAdminCannotSearchStudentDirectory() {
        CustomUserDetails principal = principal(Role.STUDENT, 1L);
        doThrow(new ForbiddenException("Admin or Teacher role is required"))
                .when(accessControl).requireAdminOrTeacher(principal);

        assertThrows(
                ForbiddenException.class,
                () -> service.search(null, 0, 10, "id", "asc", principal)
        );
    }

    @Test
    void ownerCanReadOwnStudentRecord() {
        Student student = new Student();
        student.setId(5L);
        StudentResponse expected = StudentResponse.builder().id(5L).build();
        CustomUserDetails principal = principal(Role.STUDENT, 5L);

        when(studentRepository.findById(5L)).thenReturn(Optional.of(student));
        when(mapper.toResponse(student)).thenReturn(expected);

        assertEquals(5L, service.getById(5L, principal).getId());
        verify(accessControl).canAccessStudent(principal, 5L);
    }

    private StudentRequest request() {
        StudentRequest request = new StudentRequest();
        request.setRollNumber("CSE-001");
        request.setFullName("Test Student");
        request.setEmail("student@example.com");
        request.setDateOfBirth(LocalDate.of(2004, 1, 1));
        request.setAdmissionDate(LocalDate.of(2026, 1, 1));
        request.setCourseId(3L);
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
