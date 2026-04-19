package com.hms.dto.request;
import jakarta.validation.constraints.*;
import lombok.Data;
@Data
public class AssignTaskRequestDTO {
    @NotNull public Long staffId;
}
