package com.hms.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * BED – Belongs to a Room. One Bed is assigned to exactly one Student at a time.
 *
 * DB-LEVEL INTEGRITY:
 *   - Unique constraint on (room_id, bed_label): prevents duplicate bed names in a room.
 *   - @Version for optimistic locking: prevents race conditions when two concurrent
 *     requests attempt to allocate the same bed simultaneously.
 *
 * INVARIANT: status = OCCUPIED iff a Student.allocatedBed points to this bed.
 */
@Entity
@Table(name = "beds",
       uniqueConstraints = @UniqueConstraint(
           name = "uk_bed_room_label",
           columnNames = {"room_id", "bed_label"}
       ))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Bed {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "bed_label", nullable = false)
    private String bedLabel;    // e.g. "B1", "B2", "B3"

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BedStatus status = BedStatus.AVAILABLE;

    /** Nullable: set when a student is allocated to this bed. */
    @OneToOne(mappedBy = "allocatedBed", fetch = FetchType.LAZY)
    private Student occupant;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    /**
     * Optimistic lock version — ensures that concurrent allocation attempts
     * fail with an optimistic locking exception rather than silently
     * double-allocating the same bed.
     */
    @Version
    private Long version;

    public enum BedStatus { AVAILABLE, OCCUPIED, MAINTENANCE }
}
