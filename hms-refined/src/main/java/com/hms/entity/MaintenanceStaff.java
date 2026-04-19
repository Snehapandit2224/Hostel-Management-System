package com.hms.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * MAINTENANCE_STAFF – Specializes the abstract User.
 * Can view and update progress on assigned maintenance tasks only.
 */
@Entity
@Table(name = "maintenance_staff")
@PrimaryKeyJoinColumn(name = "user_id")
@DiscriminatorValue("MAINTENANCE_STAFF")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class MaintenanceStaff extends User {

    @Column(nullable = false)
    private String fullName;

    private String employeeId;

    /** e.g. PLUMBING, ELECTRICAL, CARPENTRY, NETWORK */
    private String specialization;

    private String phoneNumber;
}
