package com.cse.sms.service;

import com.cse.sms.dto.DashboardStatsResponse;
import com.cse.sms.entity.AnnouncementStatus;
import com.cse.sms.entity.Attendance;
import com.cse.sms.entity.AttendanceStatus;
import com.cse.sms.entity.FeeStatus;
import com.cse.sms.entity.Mark;
import com.cse.sms.entity.Role;
import com.cse.sms.entity.Student;
import com.cse.sms.entity.StudentSubject;
import com.cse.sms.entity.Subject;
import com.cse.sms.entity.Teacher;
import com.cse.sms.entity.TeacherSubject;
import com.cse.sms.entity.User;
import com.cse.sms.repository.AnnouncementRepository;
import com.cse.sms.repository.AttendanceRepository;
import com.cse.sms.repository.CourseRepository;
import com.cse.sms.repository.FeeRepository;
import com.cse.sms.repository.MarkRepository;
import com.cse.sms.repository.StudentRepository;
import com.cse.sms.repository.StudentSubjectRepository;
import com.cse.sms.repository.SubjectRepository;
import com.cse.sms.repository.TeacherRepository;
import com.cse.sms.repository.TeacherSubjectRepository;
import com.cse.sms.repository.UserRepository;
import com.cse.sms.security.CustomUserDetails;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

/** Tests that dashboard statistics are scoped to the authenticated role. */
@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private TeacherRepository teacherRepository;

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private SubjectRepository subjectRepository;

    @Mock
    private FeeRepository feeRepository;

    @Mock
    private AnnouncementRepository announcementRepository;

    @Mock
    private TeacherSubjectRepository teacherSubjectRepository;

    @Mock
    private StudentSubjectRepository studentSubjectRepository;

    @Mock
    private AttendanceRepository attendanceRepository;

    @Mock
    private MarkRepository markRepository;

    @InjectMocks
    private DashboardService service;

    @Test
    void adminStatsIncludeSystemWideCounters() {
        when(userRepository.count()).thenReturn(10L);
        when(studentRepository.count()).thenReturn(30L);
        when(teacherRepository.count()).thenReturn(5L);
        when(courseRepository.count()).thenReturn(4L);
        when(subjectRepository.count()).thenReturn(20L);
        when(feeRepository.countByStatus(FeeStatus.PENDING)).thenReturn(7L);
        when(announcementRepository.countByStatus(AnnouncementStatus.PUBLISHED)).thenReturn(3L);

        DashboardStatsResponse result = service.getStats(principal(Role.ADMIN, null, null));

        assertEquals(Role.ADMIN, result.getRole());
        assertEquals(10, result.getTotalUsers());
        assertEquals(30, result.getTotalStudents());
        assertEquals(5, result.getTotalTeachers());
        assertEquals(4, result.getTotalCourses());
        assertEquals(20, result.getTotalSubjects());
        assertEquals(7, result.getPendingFees());
        assertEquals(3, result.getPublishedAnnouncements());
    }

    @Test
    void teacherStatsUseOnlyAssignedSubjects() {
        Subject subject = new Subject();
        subject.setId(10L);
        TeacherSubject assignment = new TeacherSubject();
        assignment.setSubject(subject);
        StudentSubject first = enrollment(20L, subject);
        StudentSubject second = enrollment(21L, subject);

        when(teacherSubjectRepository.findByTeacher_Id(3L)).thenReturn(List.of(assignment));
        when(studentSubjectRepository.findBySubject_Id(10L)).thenReturn(List.of(first, second));
        when(attendanceRepository.findBySubject_IdOrderByAttendanceDateDesc(10L))
                .thenReturn(List.of(
                        attendance(AttendanceStatus.PRESENT),
                        attendance(AttendanceStatus.PRESENT)
                ));
        when(markRepository.findBySubject_Id(10L))
                .thenReturn(List.of(new Mark(), new Mark(), new Mark()));

        DashboardStatsResponse result = service.getStats(principal(Role.TEACHER, null, 3L));

        assertEquals(Role.TEACHER, result.getRole());
        assertEquals(1, result.getAssignedSubjects());
        assertEquals(2, result.getAssignedStudents());
        assertEquals(3, result.getMarksRecorded());
        assertEquals(new BigDecimal("100.00"), result.getAttendancePercentage());
    }

    @Test
    void studentStatsUseOnlyOwnRecords() {
        when(studentSubjectRepository.findByStudent_Id(9L))
                .thenReturn(List.of(new StudentSubject(), new StudentSubject()));
        when(markRepository.findByStudent_IdOrderByAcademicYearDesc(9L))
                .thenReturn(List.of(new Mark(), new Mark(), new Mark()));
        when(attendanceRepository.findByStudent_IdOrderByAttendanceDateDesc(9L))
                .thenReturn(List.of(
                        attendance(AttendanceStatus.PRESENT),
                        attendance(AttendanceStatus.PRESENT),
                        attendance(AttendanceStatus.PRESENT),
                        attendance(AttendanceStatus.ABSENT)
                ));

        DashboardStatsResponse result = service.getStats(principal(Role.STUDENT, 9L, null));

        assertEquals(Role.STUDENT, result.getRole());
        assertEquals(2, result.getEnrolledSubjects());
        assertEquals(3, result.getMarksRecorded());
        assertEquals(new BigDecimal("75.00"), result.getAttendancePercentage());
    }

    private StudentSubject enrollment(Long studentId, Subject subject) {
        Student student = new Student();
        student.setId(studentId);
        StudentSubject enrollment = new StudentSubject();
        enrollment.setStudent(student);
        enrollment.setSubject(subject);
        return enrollment;
    }

    private Attendance attendance(AttendanceStatus status) {
        Attendance attendance = new Attendance();
        attendance.setStatus(status);
        return attendance;
    }

    private CustomUserDetails principal(Role role, Long studentId, Long teacherId) {
        User user = new User();
        user.setId(1L);
        user.setEmail("user@example.com");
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
