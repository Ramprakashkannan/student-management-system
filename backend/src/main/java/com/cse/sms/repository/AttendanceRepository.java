package com.cse.sms.repository;

import com.cse.sms.entity.Attendance;
import com.cse.sms.entity.AttendanceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    boolean existsByStudent_IdAndSubject_IdAndAttendanceDate(
            Long studentId, Long subjectId, LocalDate attendanceDate
    );

    List<Attendance> findByStudent_IdOrderByAttendanceDateDesc(Long studentId);

    List<Attendance> findByStudent_IdAndSubject_IdOrderByAttendanceDateDesc(
            Long studentId, Long subjectId
    );

    List<Attendance> findBySubject_IdAndAttendanceDate(Long subjectId, LocalDate attendanceDate);

    List<Attendance> findBySubject_IdOrderByAttendanceDateDesc(Long subjectId);

    List<Attendance> findByStudent_IdAndAttendanceDateBetween(
            Long studentId, LocalDate from, LocalDate to
    );

    long countByStudent_IdAndStatus(Long studentId, AttendanceStatus status);

    long countBySubject_IdAndAttendanceDate(Long subjectId, LocalDate attendanceDate);
}
