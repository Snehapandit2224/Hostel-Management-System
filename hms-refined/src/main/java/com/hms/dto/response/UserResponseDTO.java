package com.hms.dto.response;

import lombok.*;

/**
 * UserResponseDTO – enriched current-user DTO.
 * NAMING STANDARD: All response DTOs use ResponseDTO suffix.
 * FRONTEND-READINESS: Contains all fields needed for:
 *   - Role-based dashboard rendering
 *   - Navigation profile display
 *   - Auth state persistence in the frontend
 *
 * fullName is resolved from the concrete subtype by AuthServiceImpl.
 */
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class UserResponseDTO {
    private Long id;
    private String username;
    private String email;
    private String role;
    private boolean active;
    private String fullName;    // Resolved from Student/Warden/Staff/Admin subtype
}
