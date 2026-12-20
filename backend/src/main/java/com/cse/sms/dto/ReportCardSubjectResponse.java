package com.cse.sms.dto;

import com.cse.sms.entity.ExaminationType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/** One mark row on a report card with its calculated grade. */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReportCardSubjectResponse {

    private Long subjectId;
    private String subjectCode;
    private String subjectName;
    private Integer credits;
    private ExaminationType examinationType;
    private BigDecimal marksObtained;
    private BigDecimal maximumMarks;
    private BigDecimal percentage;
    private String grade;
    private BigDecimal gradePoints;
}
