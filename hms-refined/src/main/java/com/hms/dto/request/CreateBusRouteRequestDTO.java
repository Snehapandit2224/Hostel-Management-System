package com.hms.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateBusRouteRequestDTO {
    @NotBlank public String routeCode;
    @NotBlank public String routeName;
    @NotBlank public String fromStop;
    @NotBlank public String toStop;
    public String estimatedDuration;
}