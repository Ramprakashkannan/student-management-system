package com.cse.sms.service;

import com.cse.sms.dto.AttendanceRequest;
import com.cse.sms.dto.AttendanceResponse;
import com.cse.sms.dto.AttendanceSummaryResponse;
import com.cse.sms.entity.Attendance;
import com.cse.sms.entity.AttendanceStatus;
import com.cse.sms.entity.Role;
import com.cse.sms.entity.Student;
import com.cse.sms.entity.Subject;
import com.cse.sms.entity.User;
import com.cse.sms.exception.DuplicateResourceException;
import com.cse.sms.mapper.AttendanceMapper;
import com.cse.sms.repository.AttendanceRepository;
import com.cse.sms.repository.StudentRepository;
import com.cse.sms.repository.StudentSubjectRepository;
import com.cse.sms.repository.SubjectRepository;
import com.cse.sms.repository.TeacherRepository;
import com.cse.sms.repository.TeacherSubjectRepository;
import com.cse.sms.security.AccessControlService;
import com.cse.sms.security.CustomUserDetails;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Tests attendance enrollment checks, duplicate prevention, and percentage reporting. */
@ExtendWith(MockitoExtension.class)
class AttendanceServiceTest {

    @Mock
    private AttendanceRepository attendanceRepository;

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private SubjectRepository subjectRepository;

    @Mock
    private TeacherRepository teacherRepository;

    @Mock
    private StudentSubjectRepository studentSubjectRepository;

    @Mock
    private TeacherSubjectRepository teacherSubjectRepository;

    @Mock
    private AttendanceMapper mapper;

    @Mock
    private AccessControlService accessControl;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private AttendanceService service;

    @Test
    void recordSavesAttendanceForEnrolledStudent() {
        CustomUserDetails principal = principal();
        Student student = student();
        Subject subject = subject();
        Attendance attendance = attendance(1L, LocalDate.of(2026, 1, 10), AttendanceStatus.PRESENT);
        AttendanceResponse expected = AttendanceResponse.builder().id(1L).build();

        when(studentSubjectRepository.existsByStudent_IdAndSubject_Id(5L, 6L)).thenReturn(true);
        when(studentRepository.findById(5L)).thenReturn(Optional.of(student));
        when(subjectRepository.findById(6L)).thenReturn(Optional.of(subject));
        when(mapper.toEntity(any(), eq(student), eq(subject), isNull())).thenReturn(attendance);
        when(attendanceRepository.save(attendance)).thenReturn(attendance);
        when(mapper.toResponse(attendance)).thenReturn(expected);

        assertEquals(1L, service.record(request(), principal).getId());
        verify(accessControl).requireTeacherForSubject(principal, 6L);
        verify(attendanceRepository).save(attendance);
    }

    @Test
    void recordRejectsDuplicateStudentSubjectDate() {
        Attendance existing = attendance(9L, LocalDate.of(2026, 1, 10), AttendanceStatus.PRESENT);
        when(studentSubjectRepository.existsByStudent_IdAndSubject_Id(5L, 6L)).thenReturn(true);
        when(attendanceRepository.findByStudent_IdAndSubject_IdOrderByAttendanceDateDesc(5L, 6L))
                .thenReturn(List.of(existing));

        assertThrows(
                DuplicateResourceException.class,
                () -> service.record(request(), principal())
        );
        verify(attendanceRepository, never()).save(any());
    }

    @Test
    void getPercentageCountsPresentRecordsOnly() {
        List<Attendance> records = List.of(
                attendance(1L, LocalDate.of(2026, 1, 10), AttendanceStatus.PRESENT),
                attendance(2L, LocalDate.of(2026, 1, 11), AttendanceStatus.ABSENT),
                attendance(3L, LocalDate.of(2026, 1, 12), AttendanceStatus.PRESENT),
                attendance(4L, LocalDate.of(2026, 1, 13), AttendanceStatus.LATE)
        );
        when(attendanceRepository.findByStudent_IdOrderByAttendanceDateDesc(5L)).thenReturn(records);
        when(studentRepository.findById(5L)).thenReturn(Optional.of(student()));

        AttendanceSummaryResponse result =
                service.getPercentage(5L, null, null, null, principal());

        assertEquals(4, result.getTotalRecords());
        assertEquals(2, result.getPresent());
        assertEquals(1, result.getAbsent());
        assertEquals(1, result.getLate());
        assertEquals(new BigDecimal("50.00"), result.getAttendancePercentage());
        assertEquals("Test Student", result.getStudentName());
    }

    private AttendanceRequest request() {
        AttendanceRequest request = new AttendanceRequest();
        request.setStudentId(5L);
        request.setSubjectId(6L);
        request.setAttendanceDate(LocalDate.of(2026, 1, 10));
        request.setStatus(AttendanceStatus.PRESENT);
        return request;
    }

    private Attendance attendance(Long id, LocalDate date, AttendanceStatus status) {
        Attendance attendance = new Attendance();
        attendance.setId(id);
        attendance.setStudent(student());
        attendance.setSubject(subject());
        attendance.setAttendanceDate(date);
        attendance.setStatus(status);
        return attendance;
    }

    private Student student() {
        Student student = new Student();
        student.setId(5L);
        student.setFullName("Test Student");
        return student;
    }

    private Subject subject() {
        Subject subject = new Subject();
        subject.setId(6L);
        subject.setName("Programming");
        return subject;
    }

    private CustomUserDetails principal() {
        User user = new User();
        user.setId(1L);
        user.setEmail("admin@example.com");
        user.setPasswordHash("unused");
        user.setRole(Role.ADMIN);
        user.setEnabled(true);
        return new CustomUserDetails(user);
    }
}
