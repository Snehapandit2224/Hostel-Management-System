package com.hms.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * RegisterRequestDTO – DTO for user registration.
 * NAMING STANDARD: All request DTOs use RequestDTO suffix.
 */
@Data
public class RegisterRequestDTO {

    @NotBlank private String username;

    @Email @NotBlank private String email;

    @NotBlank @Size(min = 6) private String password;

    /** STUDENT | WARDEN | MAINTENANCE_STAFF | ADMIN */
    @NotBlank private String role;

    @NotBlank private String fullName;

    // Student-specific (optional for non-students)
    private String usn;
    private String department;
    private int semester;
    private String phoneNumber;
    private String parentPhoneNumber;

    // Staff/Warden/Admin
    private String employeeId;
    private String assignedBlock;   // Warden only
    private String specialization;  // MaintenanceStaff only
}
