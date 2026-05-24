package com.quizai.service;

import com.quizai.entity.Notification;
import com.quizai.entity.User;
import com.quizai.entity.enums.NotificationType;
import com.quizai.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class NotificationService {

    private final NotificationRepository notificationRepository;

    // Create notification
    public void createNotification(User user, String title, String message,
            NotificationType type) {

        Notification notification = Notification.builder()
                .user(user)
                .title(title)
                .message(message)
                .type(type)
                .build();

        notificationRepository.save(notification);

        log.info("Notification created for user {}: {}", user.getId(), title);
    }

    // Get all notifications for user
    @Transactional(readOnly = true)
    public List<Notification> getAll(Long userId, int page, int size) {
        return notificationRepository
                .findByUserIdOrderByCreatedAtDesc(userId, PageRequest.of(page, size))
                .getContent();
    }

    // Get unread count
    @Transactional(readOnly = true)
    public Long getUnreadCount(Long userId) {
        return notificationRepository.countByUserIdAndIsReadFalse(userId);
    }

    // Mark all notifications as read
    public void markAllRead(Long userId) {
        List<Notification> notifications = notificationRepository
                .findByUserIdOrderByCreatedAtDesc(userId, PageRequest.of(0, Integer.MAX_VALUE))
                .getContent();

        notifications.forEach(notification -> notification.setIsRead(true));

        notificationRepository.saveAll(notifications);

        log.info("All notifications marked as read for user {}", userId);
    }

    // Mark one notification as read
    public void markRead(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found with id: " + notificationId));

        notification.setIsRead(true);
        notificationRepository.save(notification);

        log.info("Notification {} marked as read", notificationId);
    }
}