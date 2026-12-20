package com.cse.sms.dto;

import com.cse.sms.entity.AnnouncementStatus;
import com.cse.sms.entity.AnnouncementTarget;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/** Validated payload for creating or updating an announcement. */
@Getter
@Setter
public class AnnouncementRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 200, message = "Title must not exceed 200 characters")
    private String title;

    @NotBlank(message = "Content is required")
    private String content;

    @NotNull(message = "Target role is required")
    private AnnouncementTarget targetRole;

    private Long courseId;

    private Long createdByUserId;

    private LocalDateTime publishedAt;

    private LocalDateTime expiresAt;

    @NotNull(message = "Status is required")
    private AnnouncementStatus status;
}
