package com.cse.sms.dto;

import com.cse.sms.entity.ExaminationType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Mark API representation. */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MarkResponse {

    private Long id;
    private Long studentId;
    private String studentName;
    private Long subjectId;
    private String subjectName;
    private ExaminationType examinationType;
    private BigDecimal marksObtained;
    private BigDecimal maximumMarks;
    private BigDecimal percentage;
    private LocalDate examDate;
    private String academicYear;
    private Integer semester;
    private String remarks;
    private Long recordedByTeacherId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
