package com.hms.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * LoginRequestDTO – DTO for user login.
 * NAMING STANDARD: All request DTOs use RequestDTO suffix.
 */
@Data
public class LoginRequestDTO {
    @NotBlank private String username;
    @NotBlank private String password;
}
