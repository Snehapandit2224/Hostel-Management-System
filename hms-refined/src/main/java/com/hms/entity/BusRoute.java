package com.hms.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "bus_routes")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class BusRoute {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String routeCode;

    @Column(nullable = false)
    private String routeName;

    @Column(nullable = false)
    private String fromStop;

    @Column(nullable = false)
    private String toStop;

    private String estimatedDuration;

    @Column(nullable = false)
    private boolean active = true;

    @OneToMany(mappedBy = "busRoute", fetch = FetchType.LAZY)
    private List<Bus> buses = new ArrayList<>();

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @Version
    private Long version;
}