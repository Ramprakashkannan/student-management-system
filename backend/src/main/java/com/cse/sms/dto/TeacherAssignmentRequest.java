package com.cse.sms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

/** Payload for assigning a teacher to a subject in an academic year. IDs come from the path. */
@Getter
@Setter
public class TeacherAssignmentRequest {

    @NotBlank(message = "Academic year is required")
    @Pattern(regexp = "^\\d{4}-\\d{4}$", message = "Academic year must use YYYY-YYYY format")
    private String academicYear;
}
