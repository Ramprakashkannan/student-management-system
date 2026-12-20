package com.cse.sms.dto;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * Limited, self-service profile fields. Role, email, marks and enrollment data
 * cannot be changed through this payload.
 */
@Getter
@Setter
public class ProfileUpdateRequest {

    @Size(max = 30, message = "Phone must not exceed 30 characters")
    private String phone;

    @Size(max = 500, message = "Address must not exceed 500 characters")
    private String address;

    @Size(max = 150, message = "Department must not exceed 150 characters")
    private String department;
}
