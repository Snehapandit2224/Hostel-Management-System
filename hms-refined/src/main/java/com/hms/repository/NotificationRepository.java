package com.hms.repository;

import com.hms.entity.Notification;
import com.hms.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByRecipientOrderByCreatedAtDesc(User recipient);

    List<Notification> findByRecipientAndIsRead(User recipient, boolean isRead);

    long countByRecipientAndIsRead(User recipient, boolean isRead);
}
