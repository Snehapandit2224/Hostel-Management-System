package com.hms.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * ROOM – Aggregates Bed objects.
 *
 * DB-LEVEL INTEGRITY:
 *   - roomNumber is unique (already).
 *   - @Version for optimistic locking on status updates.
 *
 * OCCUPANCY: getOccupiedBedCount() is derived from the beds collection
 *   rather than stored, to avoid inconsistency.
 */
@Entity
@Table(name = "rooms")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Room {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String roomNumber;       // e.g. "A-101"

    @Column(nullable = false)
    private String block;            // e.g. "A", "B", "Girls-Block"

    @Column(nullable = false)
    private int floor;

    @Column(nullable = false)
    private int capacity;            // Total beds allowed

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RoomType roomType;       // SINGLE, DOUBLE, TRIPLE

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RoomStatus status = RoomStatus.AVAILABLE;

    @OneToMany(mappedBy = "room", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Bed> beds = new ArrayList<>();

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    /**
     * Optimistic locking for concurrent room status updates.
     * Prevents lost-update when Warden and Admin both update room status.
     */
    @Version
    private Long version;

    /** Derived: count of occupied beds — computed, never stored (no redundancy). */
    public int getOccupiedBedCount() {
        return (int) beds.stream()
                .filter(b -> b.getStatus() == Bed.BedStatus.OCCUPIED)
                .count();
    }

    public boolean hasAvailableBed() {
        return beds.stream().anyMatch(b -> b.getStatus() == Bed.BedStatus.AVAILABLE);
    }

    public enum RoomType { SINGLE, DOUBLE, TRIPLE }

    public enum RoomStatus { AVAILABLE, PARTIALLY_OCCUPIED, FULL, UNDER_MAINTENANCE }
}
