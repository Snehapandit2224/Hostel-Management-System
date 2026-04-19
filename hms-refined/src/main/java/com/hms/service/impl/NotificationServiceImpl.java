package com.hms.service.impl;

import com.hms.dto.response.NotificationResponseDTO;
import com.hms.entity.Notification;
import com.hms.entity.User;
import com.hms.exception.ResourceNotFoundException;
import com.hms.exception.UnauthorizedAccessException;
import com.hms.repository.NotificationRepository;
import com.hms.repository.UserRepository;
import com.hms.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notifRepo;
    private final UserRepository userRepo;

    @Override
    public List<NotificationResponseDTO> getMyNotifications(String username) {
        User user = getUser(username);
        return notifRepo.findByRecipientOrderByCreatedAtDesc(user)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    public List<NotificationResponseDTO> getUnreadNotifications(String username) {
        User user = getUser(username);
        return notifRepo.findByRecipientAndIsRead(user, false)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void markAsRead(Long notificationId, String username) {
        Notification n = notifRepo.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found: " + notificationId));
        if (!n.getRecipient().getUsername().equals(username)) {
            throw new UnauthorizedAccessException("Cannot mark another user's notification as read.");
        }
        n.setRead(true);
        notifRepo.save(n);
    }

    @Override
    @Transactional
    public void markAllAsRead(String username) {
        User user = getUser(username);
        List<Notification> unread = notifRepo.findByRecipientAndIsRead(user, false);
        unread.forEach(n -> n.setRead(true));
        notifRepo.saveAll(unread);
    }

    @Override
    public long getUnreadCount(String username) {
        User user = getUser(username);
        return notifRepo.countByRecipientAndIsRead(user, false);
    }

    private NotificationResponseDTO toResponse(Notification n) {
        return NotificationResponseDTO.builder()
                .id(n.getId())
                .title(n.getTitle())
                .message(n.getMessage())
                .type(n.getType().name())
                .referenceId(n.getReferenceId())
                .referenceType(n.getReferenceType())
                .isRead(n.isRead())
                .createdAt(n.getCreatedAt())
                .build();
    }

    private User getUser(String username) {
        return userRepo.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
    }
}
