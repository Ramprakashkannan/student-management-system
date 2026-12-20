package com.cse.sms.service;

import com.cse.sms.dto.MarkResponse;
import com.cse.sms.dto.ReportCardResponse;
import com.cse.sms.entity.Course;
import com.cse.sms.entity.ExaminationType;
import com.cse.sms.entity.Mark;
import com.cse.sms.entity.Role;
import com.cse.sms.entity.Student;
import com.cse.sms.entity.Subject;
import com.cse.sms.entity.User;
import com.cse.sms.exception.ForbiddenException;
import com.cse.sms.repository.MarkRepository;
import com.cse.sms.repository.StudentRepository;
import com.cse.sms.security.AccessControlService;
import com.cse.sms.security.CustomUserDetails;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** Tests role-safe result listing and report-card aggregation. */
@ExtendWith(MockitoExtension.class)
class ResultServiceTest {

    @Mock
    private MarkRepository markRepository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private AccessControlService accessControl;

    @Mock
    private MarkService markService;

    private ResultService service;

    @BeforeEach
    void setUp() {
        service = new ResultService(
                markRepository, studentRepository, accessControl, markService, new GradeService()
        );
    }

    @Test
    void getMarksDelegatesToRoleFilteredMarkService() {
        CustomUserDetails principal = principal(Role.STUDENT, 5L);
        List<MarkResponse> expected = List.of(MarkResponse.builder().id(1L).build());
        when(markService.getByStudent(5L, principal)).thenReturn(expected);

        assertEquals(expected, service.getMarks(5L, principal));
        verify(accessControl).canAccessStudent(principal, 5L);
    }

    @Test
    void reportCardAggregatesExamComponentsPerSubject() {
        when(studentRepository.findById(5L)).thenReturn(Optional.of(student()));
        when(markRepository.findByStudent_IdAndAcademicYear(5L, "2026-2027"))
                .thenReturn(marks());

        ReportCardResponse result =
                service.getReportCard(5L, "2026-2027", null, principal(Role.ADMIN, null));

        assertEquals(2, result.getSubjects().size());
        assertEquals(new BigDecimal("85.00"), result.getSubjects().get(0).getMarksObtained());
        assertEquals(new BigDecimal("100.00"), result.getSubjects().get(0).getMaximumMarks());
        assertEquals("A", result.getSubjects().get(0).getGrade());
        assertEquals("B+", result.getSubjects().get(1).getGrade());
        assertEquals(new BigDecimal("3.80"), result.getGpa());
        assertEquals(new BigDecimal("160.00"), result.getTotalMarksObtained());
        assertEquals(new BigDecimal("200.00"), result.getTotalMaximumMarks());
        assertEquals(new BigDecimal("80.00"), result.getOverallPercentage());
        assertEquals("A", result.getOverallGrade());
        assertEquals("CSE", result.getCourseName());
    }

    @Test
    void reportCardUsesLatestYearWhenYearIsOmitted() {
        Mark latest = marks().get(0);
        when(studentRepository.findById(5L)).thenReturn(Optional.of(student()));
        when(markRepository.findByStudent_IdOrderByAcademicYearDesc(5L))
                .thenReturn(List.of(latest));
        when(markRepository.findByStudent_IdAndAcademicYear(5L, "2026-2027"))
                .thenReturn(List.of(latest));

        ReportCardResponse result =
                service.getReportCard(5L, null, null, principal(Role.ADMIN, null));

        assertEquals("2026-2027", result.getAcademicYear());
        assertEquals(1, result.getSubjects().size());
    }

    @Test
    void anotherStudentCannotReadReportCard() {
        CustomUserDetails principal = principal(Role.STUDENT, 6L);

        assertThrows(
                ForbiddenException.class,
                () -> service.getReportCard(5L, "2026-2027", null, principal)
        );
        verifyNoInteractions(studentRepository, markRepository);
    }

    private List<Mark> marks() {
        Subject programming = subject(10L, "CS101", "Programming", 3);
        Subject database = subject(11L, "CS102", "Database", 2);

        Mark internal = mark(1L, programming, ExaminationType.INTERNAL, "40", "50", 1);
        Mark finalExam = mark(2L, programming, ExaminationType.FINAL, "45", "50", 1);
        Mark dbFinal = mark(3L, database, ExaminationType.FINAL, "75", "100", 1);
        return List.of(internal, finalExam, dbFinal);
    }

    private Mark mark(
            Long id, Subject subject, ExaminationType type,
            String obtained, String maximum, Integer semester
    ) {
        Mark mark = new Mark();
        mark.setId(id);
        mark.setSubject(subject);
        mark.setExaminationType(type);
        mark.setMarksObtained(new BigDecimal(obtained));
        mark.setMaximumMarks(new BigDecimal(maximum));
        mark.setAcademicYear("2026-2027");
        mark.setSemester(semester);
        return mark;
    }

    private Subject subject(Long id, String code, String name, Integer credits) {
        Subject subject = new Subject();
        subject.setId(id);
        subject.setCode(code);
        subject.setName(name);
        subject.setCredits(credits);
        return subject;
    }

    private Student student() {
        Course course = new Course();
        course.setId(3L);
        course.setName("CSE");

        Student student = new Student();
        student.setId(5L);
        student.setFullName("Test Student");
        student.setRollNumber("CSE-001");
        student.setCourse(course);
        return student;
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
