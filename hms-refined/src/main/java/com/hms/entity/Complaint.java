package com.hms.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * COMPLAINT – Full lifecycle from NEW → RESOLVED.
 *
 * State Diagram:
 *   NEW → UNDER_VALIDATION → ASSIGNED → IN_PROGRESS → ON_HOLD → RESOLVED / REJECTED
 *
 * Observer Pattern: status changes trigger NotificationObserver (see ComplaintServiceImpl).
 *
 * DB-LEVEL INTEGRITY:
 *   - student_id FK non-null.
 *   - @Version prevents concurrent Warden + Admin modifications.
 *   - All status/category/priority fields use enums (no magic strings).
 *
 * AUDIT: validatedAt, createdAt, updatedAt tracked for lifecycle traceability.
 */
@Entity
@Table(name = "complaints")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Complaint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ComplaintCategory category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Priority priority = Priority.MEDIUM;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ComplaintStatus status = ComplaintStatus.NEW;

    /** Room/block where the issue is located */
    private String location;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "validated_by")
    private Warden validatedBy;

    /** Audit: when warden validated this complaint */
    private LocalDateTime validatedAt;

    private String rejectionReason;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    /** Optimistic locking: guard against concurrent validation/rejection. */
    @Version
    private Long version;

    public enum ComplaintCategory { PLUMBING, ELECTRICAL, FURNITURE, CLEANLINESS, NETWORK, OTHER }

    public enum Priority { LOW, MEDIUM, HIGH, URGENT }

    /**
     * ENUM STANDARDIZATION: Every complaint status is an enum value.
     * No magic strings anywhere in the codebase.
     * ComplaintStatus drives the state machine in ComplaintServiceImpl.
     */
    public enum ComplaintStatus {
        NEW, UNDER_VALIDATION, ASSIGNED, IN_PROGRESS, ON_HOLD, RESOLVED, REJECTED
    }
}
