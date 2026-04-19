package com.hms.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * HOSTEL_APPLICATION – Full lifecycle from DRAFT → COMPLETED.
 *
 * State Diagram:
 *   DRAFT → SUBMITTED → UNDER_REVIEW → APPROVED / REJECTED / WAITLISTED
 *   APPROVED → ROOM_ALLOCATED → COMPLETED
 *
 * DB-LEVEL INTEGRITY:
 *   - student_id FK non-null.
 *   - Duplicate active application prevented at service layer + DB-level by
 *     the existsByStudentAndStatusIn guard (idempotent check).
 *   - @Version for optimistic locking on concurrent reviews.
 *
 * AUDIT FIELDS: reviewedAt, createdAt, updatedAt all tracked.
 */
@Entity
@Table(name = "hostel_applications")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class HostelApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ApplicationStatus status = ApplicationStatus.DRAFT;

    private String preferredBlock;

    private String preferredRoomType;

    /**
     * Room selected by student at application time.
     * Warden later allocates only the bed within this chosen room.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "selected_room_id")
    private Room selectedRoom;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "allocated_room_id")
    private Room allocatedRoom;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "allocated_bed_id")
    private Bed allocatedBed;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewed_by")
    private Warden reviewedBy;

    /** Audit: when the warden reviewed this application */
    private LocalDateTime reviewedAt;

    private String rejectionReason;

    private String remarks;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    /** Optimistic lock: prevents concurrent review conflicts. */
    @Version
    private Long version;

    /**
     * ENUM STANDARDIZATION: All status values are enum constants.
     * ApplicationService uses these for lifecycle transition validation.
     */
    public enum ApplicationStatus {
        DRAFT, SUBMITTED, UNDER_REVIEW, APPROVED, REJECTED,
        WAITLISTED, ROOM_ALLOCATED, COMPLETED
    }
}
