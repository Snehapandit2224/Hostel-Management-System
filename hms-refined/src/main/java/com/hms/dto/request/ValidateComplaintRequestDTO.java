package com.hms.dto.request;
import jakarta.validation.constraints.*;
import lombok.Data;
@Data
public class ValidateComplaintRequestDTO {
    @NotBlank public String decision;  // VALIDATED | REJECTED
    public String rejectionReason;
    public String priority;
}
