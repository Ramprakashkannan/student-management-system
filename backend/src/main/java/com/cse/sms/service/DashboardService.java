package com.cse.sms.service;

import com.cse.sms.dto.DashboardStatsResponse;
import com.cse.sms.entity.AnnouncementStatus;
import com.cse.sms.entity.Attendance;
import com.cse.sms.entity.AttendanceStatus;
import com.cse.sms.entity.FeeStatus;
import com.cse.sms.entity.Mark;
import com.cse.sms.entity.Role;
import com.cse.sms.entity.StudentSubject;
import com.cse.sms.entity.TeacherSubject;
import com.cse.sms.exception.UnauthorizedException;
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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;

/** Builds role-aware dashboard counters from data the caller is allowed to see. */
@Service
@Transactional(readOnly = true)
public class DashboardService {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final CourseRepository courseRepository;
    private final SubjectRepository subjectRepository;
    private final FeeRepository feeRepository;
    private final AnnouncementRepository announcementRepository;
    private final TeacherSubjectRepository teacherSubjectRepository;
    private final StudentSubjectRepository studentSubjectRepository;
    private final AttendanceRepository attendanceRepository;
    private final MarkRepository markRepository;

    public DashboardService(
            UserRepository userRepository,
            StudentRepository studentRepository,
            TeacherRepository teacherRepository,
            CourseRepository courseRepository,
            SubjectRepository subjectRepository,
            FeeRepository feeRepository,
            AnnouncementRepository announcementRepository,
            TeacherSubjectRepository teacherSubjectRepository,
            StudentSubjectRepository studentSubjectRepository,
            AttendanceRepository attendanceRepository,
            MarkRepository markRepository
    ) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.teacherRepository = teacherRepository;
        this.courseRepository = courseRepository;
        this.subjectRepository = subjectRepository;
        this.feeRepository = feeRepository;
        this.announcementRepository = announcementRepository;
        this.teacherSubjectRepository = teacherSubjectRepository;
        this.studentSubjectRepository = studentSubjectRepository;
        this.attendanceRepository = attendanceRepository;
        this.markRepository = markRepository;
    }

    public DashboardStatsResponse getStats(CustomUserDetails principal) {
        if (principal == null || principal.getRole() == null) {
            throw new UnauthorizedException("Authentication is required");
        }

        return switch (principal.getRole()) {
            case ADMIN -> adminStats();
            case TEACHER -> teacherStats(principal);
            case STUDENT -> studentStats(principal);
        };
    }

    private DashboardStatsResponse adminStats() {
        return DashboardStatsResponse.builder()
                .role(Role.ADMIN)
                .totalUsers(userRepository.count())
                .totalStudents(studentRepository.count())
                .totalTeachers(teacherRepository.count())
                .totalCourses(courseRepository.count())
                .totalSubjects(subjectRepository.count())
                .pendingFees(feeRepository.countByStatus(FeeStatus.PENDING))
                .publishedAnnouncements(
                        announcementRepository.countByStatus(AnnouncementStatus.PUBLISHED)
                )
                .build();
    }

    private DashboardStatsResponse teacherStats(CustomUserDetails principal) {
        List<Long> subjectIds = assignedSubjectIds(principal.getTeacherId());

        long assignedStudents = subjectIds.stream()
                .flatMap(subjectId -> studentSubjectRepository.findBySubject_Id(subjectId).stream())
                .map(StudentSubject::getStudent)
                .filter(Objects::nonNull)
                .map(student -> student.getId())
                .filter(Objects::nonNull)
                .distinct()
                .count();

        List<Attendance> attendanceRecords = subjectIds.stream()
                .flatMap(subjectId ->
                        attendanceRepository.findBySubject_IdOrderByAttendanceDateDesc(subjectId).stream())
                .toList();
        long marksRecorded = subjectIds.stream()
                .flatMap(subjectId -> markRepository.findBySubject_Id(subjectId).stream())
                .count();

        return DashboardStatsResponse.builder()
                .role(Role.TEACHER)
                .assignedSubjects(subjectIds.size())
                .assignedStudents(assignedStudents)
                .marksRecorded(marksRecorded)
                .attendancePercentage(attendancePercentage(attendanceRecords))
                .build();
    }

    private DashboardStatsResponse studentStats(CustomUserDetails principal) {
        Long studentId = principal.getStudentId();
        if (studentId == null) {
            throw new UnauthorizedException("Student profile is not linked to this account");
        }

        List<Attendance> attendanceRecords =
                attendanceRepository.findByStudent_IdOrderByAttendanceDateDesc(studentId);
        long enrolledSubjects = studentSubjectRepository.findByStudent_Id(studentId).size();
        long marksRecorded = markRepository.findByStudent_IdOrderByAcademicYearDesc(studentId).size();

        return DashboardStatsResponse.builder()
                .role(Role.STUDENT)
                .enrolledSubjects(enrolledSubjects)
                .marksRecorded(marksRecorded)
                .attendancePercentage(attendancePercentage(attendanceRecords))
                .build();
    }

    private List<Long> assignedSubjectIds(Long teacherId) {
        if (teacherId == null) {
            return List.of();
        }
        return teacherSubjectRepository.findByTeacher_Id(teacherId).stream()
                .map(TeacherSubject::getSubject)
                .filter(Objects::nonNull)
                .map(subject -> subject.getId())
                .filter(Objects::nonNull)
                .toList();
    }

    private BigDecimal attendancePercentage(List<Attendance> records) {
        if (records.isEmpty()) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        long present = records.stream()
                .filter(record -> record.getStatus() == AttendanceStatus.PRESENT)
                .count();
        return BigDecimal.valueOf(present)
                .multiply(HUNDRED)
                .divide(BigDecimal.valueOf(records.size()), 2, RoundingMode.HALF_UP);
    }
}
