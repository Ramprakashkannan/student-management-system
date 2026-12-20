package com.cse.sms.mapper;

import com.cse.sms.dto.CourseRequest;
import com.cse.sms.dto.CourseResponse;
import com.cse.sms.entity.Course;
import org.springframework.stereotype.Component;

/** Manual mapping between Course entities and API DTOs. */
@Component
public class CourseMapper {

    public Course toEntity(CourseRequest request) {
        if (request == null) {
            return null;
        }
        Course course = new Course();
        updateEntity(course, request);
        return course;
    }

    public void updateEntity(Course course, CourseRequest request) {
        course.setCode(request.getCode());
        course.setName(request.getName());
        course.setDescription(request.getDescription());
        course.setDurationYears(request.getDurationYears());
        course.setStatus(request.getStatus());
    }

    public CourseResponse toResponse(Course course) {
        if (course == null) {
            return null;
        }
        return CourseResponse.builder()
                .id(course.getId())
                .code(course.getCode())
                .name(course.getName())
                .description(course.getDescription())
                .durationYears(course.getDurationYears())
                .status(course.getStatus())
                .createdAt(course.getCreatedAt())
                .updatedAt(course.getUpdatedAt())
                .build();
    }
}
