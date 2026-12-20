package com.cse.sms.dto;

import com.cse.sms.entity.ExaminationType;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Validated payload for recording examination marks. */
@Getter
@Setter
public class MarkRequest {

    @NotNull(message = "Student is required")
    private Long studentId;

    @NotNull(message = "Subject is required")
    private Long subjectId;

    @NotNull(message = "Examination type is required")
    private ExaminationType examinationType;

    @NotNull(message = "Marks obtained are required")
    @DecimalMin(value = "0", message = "Marks cannot be negative")
    private BigDecimal marksObtained;

    @NotNull(message = "Maximum marks are required")
    @DecimalMin(value = "0.01", message = "Maximum marks must be greater than zero")
    @DecimalMax(value = "999.99", message = "Maximum marks must not exceed 999.99")
    private BigDecimal maximumMarks;

    private LocalDate examDate;

    @NotBlank(message = "Academic year is required")
    @Pattern(regexp = "^\\d{4}-\\d{4}$", message = "Academic year must use YYYY-YYYY format")
    private String academicYear;

    @Min(value = 1, message = "Semester must be between 1 and 12")
    @Max(value = 12, message = "Semester must be between 1 and 12")
    private Integer semester;

    @Size(max = 255, message = "Remarks must not exceed 255 characters")
    private String remarks;

    private Long recordedByTeacherId;
}
