package com.hms.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BusResponseDTO {
    private Long id;
    private Long routeId;
    private String routeCode;
    private String routeName;
    private String busNumber;
    private int capacity;
    private int occupiedSeats;
    private int availableSeats;
    private boolean active;
    private boolean full;
}