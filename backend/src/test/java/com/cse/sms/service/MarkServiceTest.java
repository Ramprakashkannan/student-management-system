package com.cse.sms.service;

import com.cse.sms.dto.MarkRequest;
import com.cse.sms.dto.MarkResponse;
import com.cse.sms.entity.ExaminationType;
import com.cse.sms.entity.Role;
import com.cse.sms.entity.Student;
import com.cse.sms.entity.Subject;
import com.cse.sms.entity.User;
import com.cse.sms.exception.BadRequestException;
import com.cse.sms.exception.DuplicateResourceException;
import com.cse.sms.mapper.MarkMapper;
import com.cse.sms.repository.MarkRepository;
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
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Tests mark validation, enrollment rules, duplicates, and safe saving. */
@ExtendWith(MockitoExtension.class)
class MarkServiceTest {

    @Mock
    private MarkRepository markRepository;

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
    private MarkMapper mapper;

    @Mock
    private AccessControlService accessControl;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private MarkService service;

    @Test
    void recordRejectsMarksAboveMaximum() {
        MarkRequest request = request(BigDecimal.valueOf(101), BigDecimal.valueOf(100));

        assertThrows(BadRequestException.class, () -> service.record(request, principal()));
        verify(markRepository, never()).save(any());
    }

    @Test
    void recordRejectsStudentNotEnrolledInSubject() {
        when(studentSubjectRepository.existsByStudent_IdAndSubject_Id(5L, 6L)).thenReturn(false);
        MarkRequest request = request(BigDecimal.valueOf(80), BigDecimal.valueOf(100));

        assertThrows(BadRequestException.class, () -> service.record(request, principal()));
        verify(markRepository, never()).save(any());
    }

    @Test
    void recordRejectsDuplicateExaminationEntry() {
        MarkRequest request = request(BigDecimal.valueOf(80), BigDecimal.valueOf(100));
        when(studentSubjectRepository.existsByStudent_IdAndSubject_Id(5L, 6L)).thenReturn(true);
        when(markRepository.existsByStudent_IdAndSubject_IdAndExaminationTypeAndAcademicYear(
                5L, 6L, ExaminationType.MIDTERM, "2026-2027"
        )).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> service.record(request, principal()));
        verify(markRepository, never()).save(any());
    }

    @Test
    void recordSavesValidMark() {
        Student student = new Student();
        student.setId(5L);
        Subject subject = new Subject();
        subject.setId(6L);
        com.cse.sms.entity.Mark mark = new com.cse.sms.entity.Mark();
        mark.setId(1L);
        MarkResponse expected = MarkResponse.builder().id(1L).build();
        MarkRequest request = request(BigDecimal.valueOf(80), BigDecimal.valueOf(100));
        CustomUserDetails principal = principal();

        when(studentSubjectRepository.existsByStudent_IdAndSubject_Id(5L, 6L)).thenReturn(true);
        when(markRepository.existsByStudent_IdAndSubject_IdAndExaminationTypeAndAcademicYear(
                5L, 6L, ExaminationType.MIDTERM, "2026-2027"
        )).thenReturn(false);
        when(studentRepository.findById(5L)).thenReturn(Optional.of(student));
        when(subjectRepository.findById(6L)).thenReturn(Optional.of(subject));
        when(mapper.toEntity(any(), eq(student), eq(subject), isNull())).thenReturn(mark);
        when(markRepository.save(mark)).thenReturn(mark);
        when(mapper.toResponse(mark)).thenReturn(expected);

        assertEquals(1L, service.record(request, principal).getId());
        verify(accessControl).requireTeacherForSubject(principal, 6L);
        verify(markRepository).save(mark);
    }

    private MarkRequest request(BigDecimal obtained, BigDecimal maximum) {
        MarkRequest request = new MarkRequest();
        request.setStudentId(5L);
        request.setSubjectId(6L);
        request.setExaminationType(ExaminationType.MIDTERM);
        request.setMarksObtained(obtained);
        request.setMaximumMarks(maximum);
        request.setAcademicYear("2026-2027");
        request.setSemester(1);
        return request;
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
