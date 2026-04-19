package com.hms.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ApplicationReviewRequestDTO {
    @NotBlank public String decision;
    public String rejectionReason;
    public String remarks;
    public Long roomId;
    public Long bedId;
}
