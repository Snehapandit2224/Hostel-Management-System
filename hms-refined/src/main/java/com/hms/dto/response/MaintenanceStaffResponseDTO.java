package com.hms.dto.response;

import lombok.*;

/**
 * DTO for exposing MaintenanceStaff in API responses.
 * Used in dropdown lists for assigning tasks.
 */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
@Builder
public class MaintenanceStaffResponseDTO {
    private Long id;
    private String fullName;
    private String employeeId;
    private String specialization;
    private String phoneNumber;
}
