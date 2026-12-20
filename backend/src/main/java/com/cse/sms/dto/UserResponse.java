package com.cse.sms.dto;

import com.cse.sms.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/** User API representation. Password hash is deliberately omitted. */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {

    private Long id;
    private String email;
    private Role role;
    private boolean enabled;
    private Long studentId;
    private Long teacherId;
    private String fullName;
    private String rollNumber;
    private String teacherCode;
    private String phone;
    private String address;
    private String department;
    private LocalDateTime lastLoginAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
