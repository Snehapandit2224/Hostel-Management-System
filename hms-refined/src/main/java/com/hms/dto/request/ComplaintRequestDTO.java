package com.hms.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;

/**
 * ComplaintRequestDTO – DTO for raising a complaint.
 * NAMING STANDARD: All request DTOs use RequestDTO suffix.
 */
@Data
public class ComplaintRequestDTO {
    @NotBlank public String title;
    @NotBlank public String description;
    @NotBlank public String category;  // PLUMBING | ELECTRICAL | FURNITURE | CLEANLINESS | NETWORK | OTHER
    public String priority;            // LOW | MEDIUM | HIGH | URGENT  (default MEDIUM)
    @NotBlank public String location;
}
