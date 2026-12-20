package com.cse.sms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

/** Validated payload for assigning a teacher to a subject. */
@Getter
@Setter
public class TeacherSubjectRequest {

    @NotNull(message = "Teacher is required")
    private Long teacherId;

    @NotNull(message = "Subject is required")
    private Long subjectId;

    @NotBlank(message = "Academic year is required")
    @Pattern(regexp = "^\\d{4}-\\d{4}$", message = "Academic year must use YYYY-YYYY format")
    private String academicYear;
}
