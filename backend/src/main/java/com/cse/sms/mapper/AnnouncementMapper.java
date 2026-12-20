package com.cse.sms.mapper;

import com.cse.sms.dto.AnnouncementRequest;
import com.cse.sms.dto.AnnouncementResponse;
import com.cse.sms.entity.Announcement;
import com.cse.sms.entity.Course;
import com.cse.sms.entity.User;
import org.springframework.stereotype.Component;

/** Manual mapping between Announcement entities and API DTOs. */
@Component
public class AnnouncementMapper {

    public Announcement toEntity(
            AnnouncementRequest request, Course course, User createdBy
    ) {
        if (request == null) {
            return null;
        }

        Announcement announcement = new Announcement();
        updateEntity(announcement, request, course, createdBy);
        return announcement;
    }

    public void updateEntity(
            Announcement announcement, AnnouncementRequest request, Course course, User createdBy
    ) {
        announcement.setTitle(request.getTitle());
        announcement.setContent(request.getContent());
        announcement.setTargetRole(request.getTargetRole());
        announcement.setCourse(course);
        announcement.setCreatedBy(createdBy);
        announcement.setPublishedAt(request.getPublishedAt());
        announcement.setExpiresAt(request.getExpiresAt());
        announcement.setStatus(request.getStatus());
    }

    public AnnouncementResponse toResponse(Announcement announcement) {
        if (announcement == null) {
            return null;
        }

        Course course = announcement.getCourse();
        User createdBy = announcement.getCreatedBy();

        return AnnouncementResponse.builder()
                .id(announcement.getId())
                .title(announcement.getTitle())
                .content(announcement.getContent())
                .targetRole(announcement.getTargetRole())
                .courseId(course == null ? null : course.getId())
                .courseName(course == null ? null : course.getName())
                .createdByUserId(createdBy == null ? null : createdBy.getId())
                .publishedAt(announcement.getPublishedAt())
                .expiresAt(announcement.getExpiresAt())
                .status(announcement.getStatus())
                .createdAt(announcement.getCreatedAt())
                .updatedAt(announcement.getUpdatedAt())
                .build();
    }
}
