package com.cse.sms.mapper;

import com.cse.sms.dto.SubjectRequest;
import com.cse.sms.dto.SubjectResponse;
import com.cse.sms.entity.Course;
import com.cse.sms.entity.Subject;
import org.springframework.stereotype.Component;

/** Manual mapping between Subject entities and API DTOs. */
@Component
public class SubjectMapper {

    public Subject toEntity(SubjectRequest request, Course course) {
        if (request == null) {
            return null;
        }
        Subject subject = new Subject();
        updateEntity(subject, request, course);
        return subject;
    }

    public void updateEntity(Subject subject, SubjectRequest request, Course course) {
        subject.setCode(request.getCode());
        subject.setName(request.getName());
        subject.setDescription(request.getDescription());
        subject.setCourse(course);
        subject.setSemester(request.getSemester());
        subject.setCredits(request.getCredits());
        subject.setStatus(request.getStatus());
    }

    public SubjectResponse toResponse(Subject subject) {
        if (subject == null) {
            return null;
        }

        Course course = subject.getCourse();

        return SubjectResponse.builder()
                .id(subject.getId())
                .code(subject.getCode())
                .name(subject.getName())
                .description(subject.getDescription())
                .courseId(course == null ? null : course.getId())
                .courseName(course == null ? null : course.getName())
                .semester(subject.getSemester())
                .credits(subject.getCredits())
                .status(subject.getStatus())
                .createdAt(subject.getCreatedAt())
                .updatedAt(subject.getUpdatedAt())
                .build();
    }
}
