package com.cse.sms.dto;

import com.cse.sms.entity.EnrollmentStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

/** Payload for enrolling a student in a subject. IDs come from the path. */
@Getter
@Setter
public class StudentEnrollmentRequest {

    @NotBlank(message = "Academic year is required")
    @Pattern(regexp = "^\\d{4}-\\d{4}$", message = "Academic year must use YYYY-YYYY format")
    private String academicYear;

    @NotNull(message = "Semester is required")
    @Min(value = 1, message = "Semester must be between 1 and 12")
    @Max(value = 12, message = "Semester must be between 1 and 12")
    private Integer semester;

    @NotNull(message = "Enrollment status is required")
    private EnrollmentStatus enrollmentStatus;
}
