package com.hms.dto.request;
import jakarta.validation.constraints.*;
import lombok.Data;
@Data
public class BusPassReviewRequestDTO {
    @NotBlank public String decision; // APPROVED | REJECTED
    public String remarks;
}
