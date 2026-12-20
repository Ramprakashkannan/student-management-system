package com.cse.sms.dto;

import com.cse.sms.entity.AcademicStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/** Subject API representation. */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubjectResponse {

    private Long id;
    private String code;
    private String name;
    private String description;
    private Long courseId;
    private String courseName;
    private Integer semester;
    private Integer credits;
    private AcademicStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
