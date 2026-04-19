package com.hms.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateBusRequestDTO {
    @NotNull public Long routeId;
    @NotBlank public String busNumber;
    @NotNull @Min(1) public Integer capacity;
}