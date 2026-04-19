package com.hms.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * USER – Abstract base entity (GENERALIZATION root).
 *
 * INHERITANCE FIX: Made abstract so User cannot be instantiated directly.
 * Subclasses: Student, Warden, MaintenanceStaff, Admin.
 *
 * JOINED inheritance means each subtype gets its own table linked by FK,
 * preserving normalized DB structure.
 *
 * DIP: Services depend on User abstractions, not concrete sub-types.
 * SRP: Holds only identity/auth/audit data; role-specific logic lives in subclasses.
 *
 * @Version added for optimistic locking on concurrent updates (DB-level safety).
 */
@Entity
@Table(name = "users")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "dtype", discriminatorType = DiscriminatorType.STRING)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public abstract class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;         // BCrypt encoded

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Column(nullable = false)
    private boolean active = true;

    /** Audit: track last update for all user entities */
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    /**
     * Optimistic locking — prevents lost-update anomaly if two
     * concurrent requests modify the same user record.
     * SINGLETON PATTERN NOTE: Spring manages one UserRepository bean (singleton);
     * @Version guards against concurrent write conflicts at the DB level.
     */
    @Version
    private Long version;

    public enum Role {
        STUDENT, WARDEN, MAINTENANCE_STAFF, ADMIN
    }
}
