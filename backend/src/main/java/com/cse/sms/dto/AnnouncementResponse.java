package com.cse.sms.dto;

import com.cse.sms.entity.AnnouncementStatus;
import com.cse.sms.entity.AnnouncementTarget;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/** Announcement API representation. */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnnouncementResponse {

    private Long id;
    private String title;
    private String content;
    private AnnouncementTarget targetRole;
    private Long courseId;
    private String courseName;
    private Long createdByUserId;
    private LocalDateTime publishedAt;
    private LocalDateTime expiresAt;
    private AnnouncementStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
