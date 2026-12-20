package com.cse.sms.dto;

import com.cse.sms.entity.AcademicStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/** Course API representation. */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourseResponse {

    private Long id;
    private String code;
    private String name;
    private String description;
    private Integer durationYears;
    private AcademicStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
