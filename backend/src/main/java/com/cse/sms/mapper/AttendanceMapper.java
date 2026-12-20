package com.cse.sms.mapper;

import com.cse.sms.dto.AttendanceRequest;
import com.cse.sms.dto.AttendanceResponse;
import com.cse.sms.entity.Attendance;
import com.cse.sms.entity.Student;
import com.cse.sms.entity.Subject;
import com.cse.sms.entity.Teacher;
import org.springframework.stereotype.Component;

/** Manual mapping between Attendance entities and API DTOs. */
@Component
public class AttendanceMapper {

    public Attendance toEntity(
            AttendanceRequest request, Student student, Subject subject, Teacher markedByTeacher
    ) {
        if (request == null) {
            return null;
        }

        Attendance attendance = new Attendance();
        attendance.setStudent(student);
        attendance.setSubject(subject);
        attendance.setAttendanceDate(request.getAttendanceDate());
        attendance.setStatus(request.getStatus());
        attendance.setRemarks(request.getRemarks());
        attendance.setMarkedByTeacher(markedByTeacher);
        return attendance;
    }

    public void updateEntity(
            Attendance attendance,
            AttendanceRequest request,
            Student student,
            Subject subject,
            Teacher markedByTeacher
    ) {
        attendance.setStudent(student);
        attendance.setSubject(subject);
        attendance.setAttendanceDate(request.getAttendanceDate());
        attendance.setStatus(request.getStatus());
        attendance.setRemarks(request.getRemarks());
        attendance.setMarkedByTeacher(markedByTeacher);
    }

    public AttendanceResponse toResponse(Attendance attendance) {
        if (attendance == null) {
            return null;
        }

        return AttendanceResponse.builder()
                .id(attendance.getId())
                .studentId(attendance.getStudent() == null ? null : attendance.getStudent().getId())
                .studentName(attendance.getStudent() == null ? null : attendance.getStudent().getFullName())
                .subjectId(attendance.getSubject() == null ? null : attendance.getSubject().getId())
                .subjectName(attendance.getSubject() == null ? null : attendance.getSubject().getName())
                .attendanceDate(attendance.getAttendanceDate())
                .status(attendance.getStatus())
                .remarks(attendance.getRemarks())
                .markedByTeacherId(
                        attendance.getMarkedByTeacher() == null ? null : attendance.getMarkedByTeacher().getId()
                )
                .createdAt(attendance.getCreatedAt())
                .updatedAt(attendance.getUpdatedAt())
                .build();
    }
}
