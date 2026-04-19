package com.hms.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * WARDEN – Specializes the abstract User.
 * Responsible for a specific hostel block.
 * Delegates all business logic to the service layer (Low Coupling).
 */
@Entity
@Table(name = "wardens")
@PrimaryKeyJoinColumn(name = "user_id")
@DiscriminatorValue("WARDEN")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Warden extends User {

    @Column(nullable = false)
    private String fullName;

    private String employeeId;

    /** Hostel block this warden manages (e.g. "A", "B", "Girls-Block") */
    private String assignedBlock;

    private String phoneNumber;
}
