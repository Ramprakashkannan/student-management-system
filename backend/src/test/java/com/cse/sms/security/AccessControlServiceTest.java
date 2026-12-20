package com.cse.sms.security;

import com.cse.sms.entity.Role;
import com.cse.sms.entity.Student;
import com.cse.sms.entity.StudentSubject;
import com.cse.sms.entity.Subject;
import com.cse.sms.entity.Teacher;
import com.cse.sms.entity.User;
import com.cse.sms.exception.ForbiddenException;
import com.cse.sms.repository.StudentSubjectRepository;
import com.cse.sms.repository.TeacherSubjectRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** Tests record-level ownership rules used by every academic service. */
@ExtendWith(MockitoExtension.class)
class AccessControlServiceTest {

    @Mock
    private TeacherSubjectRepository teacherSubjectRepository;

    @Mock
    private StudentSubjectRepository studentSubjectRepository;

    @InjectMocks
    private AccessControlService service;

    @Test
    void adminCanAccessAnyStudentWithoutAssignmentLookups() {
        assertDoesNotThrow(() -> service.canAccessStudent(principal(Role.ADMIN, null, null), 99L));

        verifyNoInteractions(teacherSubjectRepository, studentSubjectRepository);
    }

    @Test
    void studentCanOnlyAccessOwnStudentRecord() {
        CustomUserDetails principal = principal(Role.STUDENT, 5L, null);

        assertDoesNotThrow(() -> service.canAccessStudent(principal, 5L));
        assertThrows(ForbiddenException.class, () -> service.canAccessStudent(principal, 6L));
    }

    @Test
    void teacherCanAccessAssignedSubjectAndEnrolledStudent() {
        CustomUserDetails principal = principal(Role.TEACHER, null, 3L);
        Subject subject = new Subject();
        subject.setId(10L);
        StudentSubject enrollment = new StudentSubject();
        enrollment.setSubject(subject);

        when(teacherSubjectRepository.existsByTeacher_IdAndSubject_Id(3L, 10L)).thenReturn(true);
        when(studentSubjectRepository.findByStudent_Id(20L)).thenReturn(List.of(enrollment));

        assertDoesNotThrow(() -> service.canAccessSubject(principal, 10L));
        assertDoesNotThrow(() -> service.canAccessStudent(principal, 20L));
    }

    @Test
    void teacherCannotAccessUnassignedSubject() {
        CustomUserDetails principal = principal(Role.TEACHER, null, 3L);

        assertThrows(ForbiddenException.class, () -> service.canAccessSubject(principal, 10L));
        assertThrows(
                ForbiddenException.class,
                () -> service.requireTeacherForSubject(principal, 10L)
        );
    }

    @Test
    void unassignedStudentCannotAccessAnotherStudentsMarks() {
        CustomUserDetails principal = principal(Role.STUDENT, 5L, null);

        assertThrows(ForbiddenException.class, () -> service.canAccessStudent(principal, 8L));
    }

    private CustomUserDetails principal(Role role, Long studentId, Long teacherId) {
        User user = new User();
        user.setId(1L);
        user.setEmail(role.name().toLowerCase() + "@example.com");
        user.setPasswordHash("unused");
        user.setRole(role);
        user.setEnabled(true);

        if (studentId != null) {
            Student student = new Student();
            student.setId(studentId);
            user.setStudent(student);
        }
        if (teacherId != null) {
            Teacher teacher = new Teacher();
            teacher.setId(teacherId);
            user.setTeacher(teacher);
        }
        return new CustomUserDetails(user);
    }
}
