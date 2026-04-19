package com.hms.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * NOTIFICATION – Created by Observer pattern events.
 *
 * Observer Pattern (Behavioral):
 *   Producers: ComplaintService, AllocationService, FeeService, etc.
 *   Consumer: NotificationService (stores + could push via email/SMS)
 */
@Entity
@Table(name = "notifications")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Recipient user (FK to users table) */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recipient_id", nullable = false)
    private User recipient;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NotificationType type;

    /** Optional reference to the related entity */
    private Long referenceId;

    private String referenceType;   // "COMPLAINT", "APPLICATION", "FEE", "BUS_PASS", "TASK"

    @Column(nullable = false)
    private boolean isRead = false;

    @CreationTimestamp
    private LocalDateTime createdAt;

    public enum NotificationType {
        ROOM_ALLOCATED, BED_ALLOCATED, APPLICATION_UPDATE,
        COMPLAINT_UPDATE, TASK_ASSIGNED, TASK_UPDATE,
        FEE_DUE, PAYMENT_SUCCESS, PAYMENT_FAILED, PAYMENT_VERIFIED,
        BUS_PASS_UPDATE, GENERAL
    }
}
