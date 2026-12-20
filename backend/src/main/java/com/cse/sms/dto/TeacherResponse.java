package com.cse.sms.dto;

import com.cse.sms.entity.EmploymentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Teacher API representation. */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeacherResponse {

    private Long id;
    private String teacherCode;
    private String fullName;
    private String email;
    private String phone;
    private String department;
    private EmploymentStatus employmentStatus;
    private LocalDate hireDate;
    private Long userId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
