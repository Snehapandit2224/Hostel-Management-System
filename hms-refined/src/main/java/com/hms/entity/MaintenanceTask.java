package com.hms.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * MAINTENANCE_TASK – Created when Warden assigns a Complaint to staff.
 *
 * Lifecycle (State Diagram):
 *   CREATED → NOTIFIED → ACKNOWLEDGED → IN_PROGRESS
 *   → PARTS_NEEDED / PAUSED → QUALITY_CHECK → COMPLETED / REOPENED
 *
 * Observer: status changes push notifications to Student and Warden.
 *
 * DB-LEVEL INTEGRITY:
 *   - complaint_id is OneToOne (one task per complaint — enforced by FK).
 *   - assigned_to FK non-null (must always have an assignee).
 *   - @Version for optimistic lock on concurrent task updates.
 *
 * AUDIT FIELDS: acknowledgedAt, completedAt, createdAt, updatedAt all tracked.
 * SRP: Task state management only. Complaint lifecycle is separate.
 */
@Entity
@Table(name = "maintenance_tasks")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class MaintenanceTask {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "complaint_id", nullable = false, unique = true)
    private Complaint complaint;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_to", nullable = false)
    private MaintenanceStaff assignedTo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_by", nullable = false)
    private Warden assignedBy;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaskStatus status = TaskStatus.CREATED;

    @Column(columnDefinition = "TEXT")
    private String workNotes;

    private String qualityCheckRemarks;

    /** Audit: when staff acknowledged the task */
    private LocalDateTime acknowledgedAt;

    /** Audit: when task was fully completed */
    private LocalDateTime completedAt;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    /** Optimistic lock: prevents concurrent staff + warden status conflicts. */
    @Version
    private Long version;

    /**
     * ENUM STANDARDIZATION: All task states are enum values.
     * MaintenanceTaskServiceImpl.validateTransition() enforces the state machine.
     */
    public enum TaskStatus {
        CREATED, NOTIFIED, ACKNOWLEDGED, IN_PROGRESS,
        PARTS_NEEDED, PAUSED, QUALITY_CHECK, COMPLETED, REOPENED
    }
}
