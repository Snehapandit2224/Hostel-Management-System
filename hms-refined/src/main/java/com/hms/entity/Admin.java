package com.hms.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * ADMIN – Specializes the abstract User.
 * Has full system access: room setup, bus pass approval, reports.
 */
@Entity
@Table(name = "admins")
@PrimaryKeyJoinColumn(name = "user_id")
@DiscriminatorValue("ADMIN")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Admin extends User {

    @Column(nullable = false)
    private String fullName;

    private String employeeId;

    private String phoneNumber;
}
