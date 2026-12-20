package com.cse.sms.dto;

import com.cse.sms.entity.EnrollmentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/** Student enrollment API representation. */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentSubjectResponse {

    private Long studentId;
    private String studentName;
    private Long subjectId;
    private String subjectName;
    private String academicYear;
    private Integer semester;
    private EnrollmentStatus enrollmentStatus;
    private LocalDateTime enrolledAt;
}
