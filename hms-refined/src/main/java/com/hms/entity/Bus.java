package com.hms.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "buses")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Bus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String busNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bus_route_id", nullable = false)
    private BusRoute busRoute;

    @Column(nullable = false)
    private int capacity;

    @Column(nullable = false)
    private int occupiedSeats = 0;

    @Column(nullable = false)
    private boolean active = true;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @Version
    private Long version;

    public int getAvailableSeats() {
        return Math.max(capacity - occupiedSeats, 0);
    }

    public boolean isFull() {
        return getAvailableSeats() <= 0;
    }
}