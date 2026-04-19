package com.hms.dto.response;

import lombok.*;

/**
 * AuthResponseDTO – returned after successful login or registration.
 * NAMING STANDARD: All response DTOs use ResponseDTO suffix.
 * FRONTEND-READINESS: Includes enough data to initialize the UI session.
 */
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class AuthResponseDTO {
    private String token;
    private String tokenType;   // Always "Bearer"
    private String username;
    private String role;
    private Long userId;
}
