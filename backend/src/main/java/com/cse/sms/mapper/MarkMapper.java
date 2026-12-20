package com.cse.sms.mapper;

import com.cse.sms.dto.MarkRequest;
import com.cse.sms.dto.MarkResponse;
import com.cse.sms.entity.Mark;
import com.cse.sms.entity.Student;
import com.cse.sms.entity.Subject;
import com.cse.sms.entity.Teacher;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Manual mapping between Mark entities and API DTOs. */
@Component
public class MarkMapper {

    public Mark toEntity(MarkRequest request, Student student, Subject subject, Teacher recordedByTeacher) {
        if (request == null) {
            return null;
        }

        Mark mark = new Mark();
        mark.setStudent(student);
        mark.setSubject(subject);
        mark.setExaminationType(request.getExaminationType());
        mark.setMarksObtained(request.getMarksObtained());
        mark.setMaximumMarks(request.getMaximumMarks());
        mark.setExamDate(request.getExamDate());
        mark.setAcademicYear(request.getAcademicYear());
        mark.setSemester(request.getSemester());
        mark.setRemarks(request.getRemarks());
        mark.setRecordedByTeacher(recordedByTeacher);
        return mark;
    }

    public void updateEntity(
            Mark mark,
            MarkRequest request,
            Student student,
            Subject subject,
            Teacher recordedByTeacher
    ) {
        mark.setStudent(student);
        mark.setSubject(subject);
        mark.setExaminationType(request.getExaminationType());
        mark.setMarksObtained(request.getMarksObtained());
        mark.setMaximumMarks(request.getMaximumMarks());
        mark.setExamDate(request.getExamDate());
        mark.setAcademicYear(request.getAcademicYear());
        mark.setSemester(request.getSemester());
        mark.setRemarks(request.getRemarks());
        mark.setRecordedByTeacher(recordedByTeacher);
    }

    public MarkResponse toResponse(Mark mark) {
        if (mark == null) {
            return null;
        }

        BigDecimal maximum = mark.getMaximumMarks();
        BigDecimal percentage = BigDecimal.ZERO;
        if (maximum != null && maximum.compareTo(BigDecimal.ZERO) > 0 && mark.getMarksObtained() != null) {
            percentage = mark.getMarksObtained()
                    .multiply(BigDecimal.valueOf(100))
                    .divide(maximum, 2, RoundingMode.HALF_UP);
        }

        return MarkResponse.builder()
                .id(mark.getId())
                .studentId(mark.getStudent() == null ? null : mark.getStudent().getId())
                .studentName(mark.getStudent() == null ? null : mark.getStudent().getFullName())
                .subjectId(mark.getSubject() == null ? null : mark.getSubject().getId())
                .subjectName(mark.getSubject() == null ? null : mark.getSubject().getName())
                .examinationType(mark.getExaminationType())
                .marksObtained(mark.getMarksObtained())
                .maximumMarks(maximum)
                .percentage(percentage)
                .examDate(mark.getExamDate())
                .academicYear(mark.getAcademicYear())
                .semester(mark.getSemester())
                .remarks(mark.getRemarks())
                .recordedByTeacherId(
                        mark.getRecordedByTeacher() == null ? null : mark.getRecordedByTeacher().getId()
                )
                .createdAt(mark.getCreatedAt())
                .updatedAt(mark.getUpdatedAt())
                .build();
    }
}
