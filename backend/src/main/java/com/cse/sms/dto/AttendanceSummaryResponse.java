package com.cse.sms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/** Aggregated attendance counts and percentage. */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceSummaryResponse {

    private Long studentId;
    private String studentName;
    private Long subjectId;
    private String subjectName;
    private long totalRecords;
    private long present;
    private long absent;
    private long late;
    private BigDecimal attendancePercentage;
}
