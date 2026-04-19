package com.hms.dto.request;
import jakarta.validation.constraints.*;
import lombok.Data;
@Data
public class CreateBedRequestDTO {
    @NotBlank public String bedLabel; // B1, B2, B3 …
}
