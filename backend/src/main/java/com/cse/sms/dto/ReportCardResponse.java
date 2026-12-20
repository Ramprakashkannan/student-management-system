package com.cse.sms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

/** Role-safe report card payload assembled from marks and profile data. */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReportCardResponse {

    private Long studentId;
    private String studentName;
    private String rollNumber;
    private String courseName;
    private String academicYear;
    private Integer semester;
    private List<ReportCardSubjectResponse> subjects;
    private BigDecimal gpa;
    private BigDecimal totalMarksObtained;
    private BigDecimal totalMaximumMarks;
    private BigDecimal overallPercentage;
    private String overallGrade;
}
