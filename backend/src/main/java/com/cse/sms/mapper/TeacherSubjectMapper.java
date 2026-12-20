package com.cse.sms.mapper;

import com.cse.sms.dto.TeacherSubjectResponse;
import com.cse.sms.entity.TeacherSubject;
import org.springframework.stereotype.Component;

/** Manual mapping for teacher assignment responses. */
@Component
public class TeacherSubjectMapper {

    public TeacherSubjectResponse toResponse(TeacherSubject assignment) {
        if (assignment == null) {
            return null;
        }

        return TeacherSubjectResponse.builder()
                .teacherId(assignment.getTeacher() == null ? null : assignment.getTeacher().getId())
                .teacherName(assignment.getTeacher() == null ? null : assignment.getTeacher().getFullName())
                .subjectId(assignment.getSubject() == null ? null : assignment.getSubject().getId())
                .subjectName(assignment.getSubject() == null ? null : assignment.getSubject().getName())
                .academicYear(assignment.getId() == null ? null : assignment.getId().getAcademicYear())
                .assignedAt(assignment.getAssignedAt())
                .build();
    }
}
