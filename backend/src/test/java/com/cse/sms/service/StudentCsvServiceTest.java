package com.cse.sms.service;

import com.cse.sms.dto.CsvImportResult;
import com.cse.sms.dto.StudentRequest;
import com.cse.sms.dto.StudentResponse;
import com.cse.sms.entity.Course;
import com.cse.sms.entity.Role;
import com.cse.sms.entity.Student;
import com.cse.sms.entity.User;
import com.cse.sms.exception.ForbiddenException;
import com.cse.sms.repository.CourseRepository;
import com.cse.sms.repository.StudentRepository;
import com.cse.sms.security.AccessControlService;
import com.cse.sms.security.CustomUserDetails;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Tests CSV export headers, admin-only import, and safe row error reporting. */
@ExtendWith(MockitoExtension.class)
class StudentCsvServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private StudentService studentService;

    @Mock
    private AccessControlService accessControl;

    @InjectMocks
    private StudentCsvService service;

    @Test
    void exportIncludesHeaderAndStudentRow() throws Exception {
        Course course = new Course();
        course.setId(3L);
        course.setCode("CSE");
        Student student = new Student();
        student.setRollNumber("CSE-001");
        student.setFullName("Test Student");
        student.setEmail("student@example.com");
        student.setDateOfBirth(LocalDate.of(2004, 1, 1));
        student.setAdmissionDate(LocalDate.of(2026, 1, 1));
        student.setCourse(course);

        when(studentRepository.findAll()).thenReturn(List.of(student));

        String csv = service.exportStudents(principal(Role.ADMIN, null));

        assertTrue(csv.contains("rollNumber,fullName,email"));
        assertTrue(csv.contains("CSE-001,Test Student,student@example.com"));
        verify(accessControl).requireAdminOrTeacher(any());
    }

    @Test
    void nonAdminCannotImport() {
        CustomUserDetails teacher = principal(Role.TEACHER, null);
        doThrow(new ForbiddenException("Admin role is required"))
                .when(accessControl).requireAdmin(teacher);

        assertThrows(ForbiddenException.class, () -> service.importStudents(csvFile(), teacher));
        verify(studentService, never()).create(any(), any());
    }

    @Test
    void invalidRowIsSkippedAndReported() throws Exception {
        CsvImportResult result = service.importStudents(
                csvFileWithInvalidStatus(), principal(Role.ADMIN, null)
        );

        assertEquals(0, result.getImported());
        assertEquals(1, result.getSkipped());
        assertEquals(1, result.getErrors().size());
        verify(studentService, never()).create(any(), any());
    }

    private MockMultipartFile csvFile() {
        return new MockMultipartFile(
                "file", "students.csv", "text/csv", "rollNumber\n".getBytes(StandardCharsets.UTF_8)
        );
    }

    private MockMultipartFile csvFileWithInvalidStatus() {
        String csv = "rollNumber,fullName,email,dateOfBirth,gender,phone,address,admissionDate,status,courseId\n"
                + "CSE-001,Test Student,student@example.com,2004-01-01,MALE,,,2026-01-01,INVALID,3\n";
        return new MockMultipartFile(
                "file", "students.csv", "text/csv", csv.getBytes(StandardCharsets.UTF_8)
        );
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
