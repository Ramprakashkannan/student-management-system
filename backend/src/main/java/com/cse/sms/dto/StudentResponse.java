package com.cse.sms.dto;

import com.cse.sms.entity.Gender;
import com.cse.sms.entity.StudentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Student API representation. No JPA entity is returned directly. */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentResponse {

    private Long id;
    private String rollNumber;
    private String fullName;
    private String email;
    private LocalDate dateOfBirth;
    private Gender gender;
    private String phone;
    private String address;
    private LocalDate admissionDate;
    private StudentStatus status;
    private Long courseId;
    private String courseName;
    private Long userId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
