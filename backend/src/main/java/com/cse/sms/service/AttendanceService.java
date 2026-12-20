package com.cse.sms.service;

import com.cse.sms.dto.AttendanceRequest;
import com.cse.sms.dto.AttendanceResponse;
import com.cse.sms.dto.AttendanceSummaryResponse;
import com.cse.sms.entity.Attendance;
import com.cse.sms.entity.AttendanceStatus;
import com.cse.sms.entity.Role;
import com.cse.sms.entity.Student;
import com.cse.sms.entity.Subject;
import com.cse.sms.entity.Teacher;
import com.cse.sms.exception.BadRequestException;
import com.cse.sms.exception.DuplicateResourceException;
import com.cse.sms.exception.ResourceNotFoundException;
import com.cse.sms.mapper.AttendanceMapper;
import com.cse.sms.repository.AttendanceRepository;
import com.cse.sms.repository.StudentRepository;
import com.cse.sms.repository.StudentSubjectRepository;
import com.cse.sms.repository.SubjectRepository;
import com.cse.sms.repository.TeacherRepository;
import com.cse.sms.repository.TeacherSubjectRepository;
import com.cse.sms.security.AccessControlService;
import com.cse.sms.security.CustomUserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

/** Attendance recording with duplicate prevention and percentage reporting. */
@Service
@Transactional
public class AttendanceService {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final AttendanceRepository attendanceRepository;
    private final StudentRepository studentRepository;
    private final SubjectRepository subjectRepository;
    private final TeacherRepository teacherRepository;
    private final StudentSubjectRepository studentSubjectRepository;
    private final TeacherSubjectRepository teacherSubjectRepository;
    private final AttendanceMapper mapper;
    private final AccessControlService accessControl;
    private final NotificationService notificationService;

    public AttendanceService(
            AttendanceRepository attendanceRepository,
            StudentRepository studentRepository,
            SubjectRepository subjectRepository,
            TeacherRepository teacherRepository,
            StudentSubjectRepository studentSubjectRepository,
            TeacherSubjectRepository teacherSubjectRepository,
            AttendanceMapper mapper,
            AccessControlService accessControl,
            NotificationService notificationService
    ) {
        this.attendanceRepository = attendanceRepository;
        this.studentRepository = studentRepository;
        this.subjectRepository = subjectRepository;
        this.teacherRepository = teacherRepository;
        this.studentSubjectRepository = studentSubjectRepository;
        this.teacherSubjectRepository = teacherSubjectRepository;
        this.mapper = mapper;
        this.accessControl = accessControl;
        this.notificationService = notificationService;
    }

    public AttendanceResponse record(AttendanceRequest request, CustomUserDetails principal) {
        accessControl.requireAdminOrTeacher(principal);
        accessControl.requireTeacherForSubject(principal, request.getSubjectId());
        ensureEnrolled(request.getStudentId(), request.getSubjectId());
        ensureNoDuplicate(null, request);

        Subject subject = findSubject(request.getSubjectId());
        Attendance attendance = mapper.toEntity(
                request,
                findStudent(request.getStudentId()),
                subject,
                resolveMarkedBy(request, principal)
        );
        Attendance saved = attendanceRepository.save(attendance);
        notificationService.notifyStudent(
                request.getStudentId(),
                "ATTENDANCE",
                "Attendance recorded",
                "Attendance for " + subject.getName() + " on " + request.getAttendanceDate() + " was recorded.",
                saved.getId()
        );
        return mapper.toResponse(saved);
    }

    public AttendanceResponse update(
            Long id, AttendanceRequest request, CustomUserDetails principal
    ) {
        Attendance attendance = findAttendance(id);
        accessControl.requireAdminOrTeacher(principal);
        accessControl.requireTeacherForSubject(principal, attendance.getSubject().getId());
        if (!attendance.getSubject().getId().equals(request.getSubjectId())) {
            accessControl.requireTeacherForSubject(principal, request.getSubjectId());
        }
        ensureEnrolled(request.getStudentId(), request.getSubjectId());
        ensureNoDuplicate(id, request);

        Subject subject = findSubject(request.getSubjectId());
        mapper.updateEntity(
                attendance,
                request,
                findStudent(request.getStudentId()),
                subject,
                resolveMarkedBy(request, principal)
        );
        Attendance saved = attendanceRepository.save(attendance);
        notificationService.notifyStudent(
                request.getStudentId(),
                "ATTENDANCE",
                "Attendance updated",
                "Attendance for " + subject.getName() + " on " + request.getAttendanceDate() + " was updated.",
                saved.getId()
        );
        return mapper.toResponse(saved);
    }

    public void delete(Long id, CustomUserDetails principal) {
        Attendance attendance = findAttendance(id);
        accessControl.requireAdminOrTeacher(principal);
        accessControl.requireTeacherForSubject(principal, attendance.getSubject().getId());
        attendanceRepository.delete(attendance);
    }

    @Transactional(readOnly = true)
    public List<AttendanceResponse> getByStudent(Long studentId, CustomUserDetails principal) {
        accessControl.canAccessStudent(principal, studentId);
        return attendanceRepository.findByStudent_IdOrderByAttendanceDateDesc(studentId).stream()
                .filter(record -> isVisibleToPrincipal(record, principal))
                .map(mapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AttendanceResponse> getBySubject(
            Long subjectId, LocalDate date, CustomUserDetails principal
    ) {
        accessControl.requireAdminOrTeacher(principal);
        accessControl.requireTeacherForSubject(principal, subjectId);

        List<Attendance> records = date == null
                ? attendanceRepository.findBySubject_IdOrderByAttendanceDateDesc(subjectId)
                : attendanceRepository.findBySubject_IdAndAttendanceDate(subjectId, date);

        return records.stream().map(mapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public AttendanceSummaryResponse getPercentage(
            Long studentId, Long subjectId, LocalDate from, LocalDate to,
            CustomUserDetails principal
    ) {
        accessControl.canAccessStudent(principal, studentId);

        List<Attendance> records = subjectId == null
                ? attendanceRepository.findByStudent_IdOrderByAttendanceDateDesc(studentId)
                : attendanceRepository.findByStudent_IdAndSubject_IdOrderByAttendanceDateDesc(
                        studentId, subjectId
                );

        List<Attendance> filtered = records.stream()
                .filter(record -> isVisibleToPrincipal(record, principal))
                .filter(record -> from == null || !record.getAttendanceDate().isBefore(from))
                .filter(record -> to == null || !record.getAttendanceDate().isAfter(to))
                .toList();

        long present = filtered.stream()
                .filter(record -> record.getStatus() == AttendanceStatus.PRESENT).count();
        long absent = filtered.stream()
                .filter(record -> record.getStatus() == AttendanceStatus.ABSENT).count();
        long late = filtered.stream()
                .filter(record -> record.getStatus() == AttendanceStatus.LATE).count();

        long total = filtered.size();
        BigDecimal percentage = total == 0
                ? BigDecimal.ZERO
                : BigDecimal.valueOf(present)
                        .multiply(HUNDRED)
                        .divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP);

        Subject subject = subjectId == null ? null : findSubject(subjectId);

        return AttendanceSummaryResponse.builder()
                .studentId(studentId)
                .studentName(findStudent(studentId).getFullName())
                .subjectId(subjectId)
                .subjectName(subject == null ? null : subject.getName())
                .totalRecords(total)
                .present(present)
                .absent(absent)
                .late(late)
                .attendancePercentage(percentage)
                .build();
    }

    private boolean isVisibleToPrincipal(Attendance record, CustomUserDetails principal) {
        if (principal.getRole() != Role.TEACHER) {
            return true;
        }
        return record.getSubject() != null
                && teacherSubjectRepository.existsByTeacher_IdAndSubject_Id(
                        principal.getTeacherId(), record.getSubject().getId()
                );
    }

    private void ensureEnrolled(Long studentId, Long subjectId) {
        if (!studentSubjectRepository.existsByStudent_IdAndSubject_Id(studentId, subjectId)) {
            throw new BadRequestException("Student is not enrolled in this subject");
        }
    }

    private void ensureNoDuplicate(Long currentId, AttendanceRequest request) {
        boolean duplicate = attendanceRepository
                .findByStudent_IdAndSubject_IdOrderByAttendanceDateDesc(
                        request.getStudentId(), request.getSubjectId()
                )
                .stream()
                .anyMatch(record -> record.getAttendanceDate().equals(request.getAttendanceDate())
                        && !record.getId().equals(currentId));

        if (duplicate) {
            throw new DuplicateResourceException(
                    "Attendance already recorded for this student, subject, and date"
            );
        }
    }

    private Teacher resolveMarkedBy(AttendanceRequest request, CustomUserDetails principal) {
        if (principal.getRole() == Role.TEACHER && principal.getTeacherId() != null) {
            return findTeacher(principal.getTeacherId());
        }
        return request.getMarkedByTeacherId() == null
                ? null
                : findTeacher(request.getMarkedByTeacherId());
    }

    private Attendance findAttendance(Long id) {
        return attendanceRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Attendance", id));
    }

    private Student findStudent(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Student", id));
    }

    private Subject findSubject(Long id) {
        return subjectRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Subject", id));
    }

    private Teacher findTeacher(Long id) {
        return teacherRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Teacher", id));
    }
}
