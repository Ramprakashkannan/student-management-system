package com.cse.sms.dto;

import com.cse.sms.entity.EmploymentStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/** Validated payload for creating or updating a teacher. */
@Getter
@Setter
public class TeacherRequest {

    @NotBlank(message = "Teacher ID is required")
    @Size(max = 50, message = "Teacher ID must not exceed 50 characters")
    private String teacherCode;

    @NotBlank(message = "Full name is required")
    @Size(max = 150, message = "Full name must not exceed 150 characters")
    private String fullName;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Size(max = 255, message = "Email must not exceed 255 characters")
    private String email;

    @Pattern(
            regexp = "^[0-9+\\-\\s()]{7,30}$",
            message = "Phone number must contain 7 to 30 digits or phone characters"
    )
    private String phone;

    @Size(max = 150, message = "Department must not exceed 150 characters")
    private String department;

    @NotNull(message = "Employment status is required")
    private EmploymentStatus employmentStatus;

    private java.time.LocalDate hireDate;
}
