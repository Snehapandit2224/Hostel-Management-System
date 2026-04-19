package com.hms.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * BUS_PASS – Student applies; Admin approves/rejects.
 *
 * OneToMany from Student: a student can have multiple bus pass records
 * over time (renewals, historical records after expiry).
 * ManyToOne back-reference on this entity.
 *
 * Lifecycle: PENDING → APPROVED / REJECTED → EXPIRED / CANCELLED
 *
 * DB-LEVEL INTEGRITY:
 *   - student_id FK non-null (mandatory relation).
 *   - @Version for optimistic locking on concurrent reviews.
 *
 * Observer: status changes trigger notifications (see BusPassServiceImpl).
 */
@Entity
@Table(name = "bus_passes")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class BusPass {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** ManyToOne side of the OneToMany on Student.busPasses */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bus_id", nullable = false)
    private Bus bus;

    @Column(nullable = false)
    private String routeNumber;

    @Column(nullable = false)
    private String fromStop;

    @Column(nullable = false)
    private String toStop;

    private LocalDate validFrom;

    private LocalDate validTo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BusPassStatus status = BusPassStatus.PENDING;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by")
    private Admin approvedBy;

    private LocalDateTime reviewedAt;

    private String remarks;

    /** Generated on approval (e.g. "BP-A3F2C1B9") */
    private String passNumber;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    /** Optimistic lock: prevents concurrent double-approval/rejection. */
    @Version
    private Long version;

    public enum BusPassStatus { PENDING, APPROVED, REJECTED, EXPIRED, CANCELLED }
}
