package com.hms.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BusRouteResponseDTO {
    private Long id;
    private String routeCode;
    private String routeName;
    private String fromStop;
    private String toStop;
    private String estimatedDuration;
    private boolean active;
    private int totalBuses;
    private int availableBuses;
}