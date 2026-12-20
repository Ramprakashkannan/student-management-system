package com.cse.sms.config;

import com.cse.sms.dto.NotificationResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Keeps one WebSocket connection per signed-in browser tab and pushes safe
 * JSON messages to the user id that was validated during the handshake.
 */
@Slf4j
@Component
public class NotificationWebSocketHandler extends TextWebSocketHandler {

    public static final String USER_ID_ATTRIBUTE = "notification.userId";
    public static final String USERNAME_ATTRIBUTE = "notification.username";

    private final Map<WebSocketSession, Long> sessionsBySession = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper;

    public NotificationWebSocketHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        Object userId = session.getAttributes().get(USER_ID_ATTRIBUTE);
        if (!(userId instanceof Long)) {
            try {
                session.close(CloseStatus.POLICY_VIOLATION.withReason("Invalid session"));
            } catch (IOException ignored) {
                // The connection is already unusable.
            }
            return;
        }
        sessionsBySession.put(session, (Long) userId);
        log.debug("Notification socket opened for user {}", userId);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        sessionsBySession.remove(session);
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        // Clients only listen. A "ping" text is acknowledged so simple clients can check the link.
        if ("ping".equalsIgnoreCase(message.getPayload())) {
            try {
                session.sendMessage(new TextMessage("pong"));
            } catch (IOException ex) {
                log.debug("Could not answer ping: {}", ex.getMessage());
            }
        }
    }

    public void sendToUser(Long userId, NotificationResponse notification) {
        if (userId == null) {
            return;
        }
        sendToUsers(Set.of(userId), notification);
    }

    public void sendToUsers(Collection<Long> userIds, NotificationResponse notification) {
        if (userIds == null || userIds.isEmpty()) {
            return;
        }

        String json;
        try {
            json = objectMapper.writeValueAsString(notification);
        } catch (JsonProcessingException ex) {
            log.warn("Could not serialize notification: {}", ex.getMessage());
            return;
        }

        TextMessage message = new TextMessage(json);
        for (Map.Entry<WebSocketSession, Long> entry : sessionsBySession.entrySet()) {
            if (!userIds.contains(entry.getValue())) {
                continue;
            }
            WebSocketSession session = entry.getKey();
            if (!session.isOpen()) {
                sessionsBySession.remove(session);
                continue;
            }
            try {
                session.sendMessage(message);
            } catch (IOException ex) {
                log.debug("Dropping stale notification socket: {}", ex.getMessage());
                sessionsBySession.remove(session);
            }
        }
    }
}
