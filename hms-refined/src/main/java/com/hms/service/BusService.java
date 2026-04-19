package com.hms.service;

import com.hms.dto.request.CreateBusRequestDTO;
import com.hms.dto.request.CreateBusRouteRequestDTO;
import com.hms.dto.response.BusResponseDTO;
import com.hms.dto.response.BusRouteResponseDTO;
import com.hms.entity.Bus;

import java.util.List;

public interface BusService {
    BusRouteResponseDTO createRoute(CreateBusRouteRequestDTO req);
    List<BusRouteResponseDTO> getAllRoutes();
    List<BusRouteResponseDTO> getAvailableRoutes();
    BusResponseDTO createBus(CreateBusRequestDTO req);
    List<BusResponseDTO> getAllBuses();
    List<BusResponseDTO> getAvailableBuses();
    List<BusResponseDTO> getAvailableBusesByRoute(Long routeId);
    Bus getBusById(Long id);
    void allocateSeat(Long busId);
    void releaseSeat(Long busId);
}