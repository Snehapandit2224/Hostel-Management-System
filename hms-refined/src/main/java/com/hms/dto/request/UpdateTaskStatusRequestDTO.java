package com.hms.dto.request;
import jakarta.validation.constraints.*;
import lombok.Data;
@Data
public class UpdateTaskStatusRequestDTO {
    @NotBlank public String status; // ACKNOWLEDGED|IN_PROGRESS|PARTS_NEEDED|PAUSED|QUALITY_CHECK|COMPLETED|REOPENED
    public String workNotes;
    public String qualityCheckRemarks;
}
