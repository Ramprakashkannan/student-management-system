package com.cse.sms.dto;

import com.cse.sms.entity.AttendanceStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Attendance API representation. */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceResponse {

    private Long id;
    private Long studentId;
    private String studentName;
    private Long subjectId;
    private String subjectName;
    private LocalDate attendanceDate;
    private AttendanceStatus status;
    private String remarks;
    private Long markedByTeacherId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
