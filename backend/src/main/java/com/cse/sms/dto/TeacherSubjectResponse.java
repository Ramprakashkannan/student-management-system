package com.cse.sms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/** Teacher assignment API representation. */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeacherSubjectResponse {

    private Long teacherId;
    private String teacherName;
    private Long subjectId;
    private String subjectName;
    private String academicYear;
    private LocalDateTime assignedAt;
}
