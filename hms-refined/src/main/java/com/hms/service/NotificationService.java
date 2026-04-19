package com.hms.service;

import com.hms.dto.response.NotificationResponseDTO;
import java.util.List;

public interface NotificationService {
    List<NotificationResponseDTO> getMyNotifications(String username);
    List<NotificationResponseDTO> getUnreadNotifications(String username);
    void markAsRead(Long notificationId, String username);
    void markAllAsRead(String username);
    long getUnreadCount(String username);
}
