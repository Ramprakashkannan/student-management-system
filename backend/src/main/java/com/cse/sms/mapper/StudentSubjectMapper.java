package com.cse.sms.mapper;

import com.cse.sms.dto.StudentSubjectResponse;
import com.cse.sms.entity.StudentSubject;
import org.springframework.stereotype.Component;

/** Manual mapping for student enrollment responses. */
@Component
public class StudentSubjectMapper {

    public StudentSubjectResponse toResponse(StudentSubject enrollment) {
        if (enrollment == null) {
            return null;
        }

        return StudentSubjectResponse.builder()
                .studentId(enrollment.getStudent() == null ? null : enrollment.getStudent().getId())
                .studentName(enrollment.getStudent() == null ? null : enrollment.getStudent().getFullName())
                .subjectId(enrollment.getSubject() == null ? null : enrollment.getSubject().getId())
                .subjectName(enrollment.getSubject() == null ? null : enrollment.getSubject().getName())
                .academicYear(enrollment.getId() == null ? null : enrollment.getId().getAcademicYear())
                .semester(enrollment.getSemester())
                .enrollmentStatus(enrollment.getEnrollmentStatus())
                .enrolledAt(enrollment.getEnrolledAt())
                .build();
    }
}
