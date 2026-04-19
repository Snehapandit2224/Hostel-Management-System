package com.hms.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

/**
 * STUDENT – Specializes User.
 *
 * DB-LEVEL INTEGRITY:
 *   - usn is unique (prevents duplicate student numbers).
 *   - @Version on the inherited User base prevents concurrent profile updates.
 *   - allocatedBed is nullable until allocation (enforced in service layer).
 *
 * BUS PASS: OneToMany relationship links all bus pass applications
 *   over time (a student may have multiple bus pass records historically).
 */
@Entity
@Table(name = "students")
@PrimaryKeyJoinColumn(name = "user_id")
@DiscriminatorValue("STUDENT")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Student extends User {

    @Column(nullable = false, unique = true)
    private String usn;             // e.g. PES1UG23CS574

    @Column(nullable = false)
    private String fullName;

    private String phoneNumber;

    private String parentPhoneNumber;

    private String department;

    private int semester;

    /**
     * Nullable until a bed is allocated.
     * INVARIANT: a student can occupy at most ONE active bed at a time.
     * Enforced by service-layer check before assignment.
     */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bed_id")
    private Bed allocatedBed;

    /**
     * BUS PASS FIX: OneToMany — a student can have multiple bus pass records
     * over time (history: applied, expired, renewed, etc.).
     * ManyToOne side is in BusPass.student.
     */
    @OneToMany(mappedBy = "student", fetch = FetchType.LAZY)
    private List<BusPass> busPasses = new ArrayList<>();
}
