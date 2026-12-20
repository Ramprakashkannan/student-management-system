package com.cse.sms.service;

import com.cse.sms.config.NotificationWebSocketHandler;
import com.cse.sms.dto.NotificationResponse;
import com.cse.sms.entity.Role;
import com.cse.sms.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Optional;
import java.util.Set;

/**
 * Builds safe live messages and pushes them to the right user accounts.
 *
 * <p>Notification delivery is best-effort: a failed socket never breaks the
 * academic operation that triggered it.</p>
 */
@Slf4j
@Service
@Transactional(readOnly = true)
public class NotificationService {

    private final NotificationWebSocketHandler socketHandler;
    private final UserRepository userRepository;

    public NotificationService(
            NotificationWebSocketHandler socketHandler,
            UserRepository userRepository
    ) {
        this.socketHandler = socketHandler;
        this.userRepository = userRepository;
    }

    public void notifyUser(Long userId, String type, String title, String message, Long entityId) {
        if (userId == null) {
            return;
        }
        push(Set.of(userId), type, title, message, entityId);
    }

    public void notifyStudent(Long studentId, String type, String title, String message, Long entityId) {
        Optional<Long> userId = userRepository.findByStudent_Id(studentId).map(user -> user.getId());
        userId.ifPresent(id -> push(Set.of(id), type, title, message, entityId));
    }

    public void notifyTeacher(Long teacherId, String type, String title, String message, Long entityId) {
        Optional<Long> userId = userRepository.findByTeacher_Id(teacherId).map(user -> user.getId());
        userId.ifPresent(id -> push(Set.of(id), type, title, message, entityId));
    }

    /** Sends to every enabled account with one of the given roles. */
    public void notifyRoles(Set<Role> roles, String type, String title, String message, Long entityId) {
        if (roles == null || roles.isEmpty()) {
            return;
        }
        Set<Long> userIds = new LinkedHashSet<>();
        userRepository.findAll().stream()
                .filter(user -> user.isEnabled())
                .filter(user -> roles.contains(user.getRole()))
                .forEach(user -> userIds.add(user.getId()));
        push(userIds, type, title, message, entityId);
    }

    private void push(Set<Long> userIds, String type, String title, String message, Long entityId) {
        if (userIds == null || userIds.isEmpty()) {
            return;
        }
        try {
            NotificationResponse notification = NotificationResponse.builder()
                    .type(type)
                    .title(title)
                    .message(message)
                    .entityId(entityId)
                    .createdAt(LocalDateTime.now())
                    .build();
            socketHandler.sendToUsers(userIds, notification);
        } catch (RuntimeException ex) {
            log.warn("Notification delivery failed: {}", ex.getMessage());
        }
    }
}
