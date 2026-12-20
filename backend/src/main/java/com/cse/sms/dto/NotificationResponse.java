package com.cse.sms.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/** Safe real-time message pushed to a signed-in user over WebSocket. */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationResponse {

    private String type;
    private String title;
    private String message;
    private Long entityId;
    private LocalDateTime createdAt;
}
