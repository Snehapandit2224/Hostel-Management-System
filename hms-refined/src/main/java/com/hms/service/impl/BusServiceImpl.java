package com.hms.service.impl;

import com.hms.dto.request.CreateBusRequestDTO;
import com.hms.dto.request.CreateBusRouteRequestDTO;
import com.hms.dto.response.BusResponseDTO;
import com.hms.dto.response.BusRouteResponseDTO;
import com.hms.entity.Bus;
import com.hms.entity.BusRoute;
import com.hms.exception.ResourceNotFoundException;
import com.hms.repository.BusRepository;
import com.hms.repository.BusRouteRepository;
import com.hms.service.BusService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class BusServiceImpl implements BusService {

    private final BusRouteRepository busRouteRepository;
    private final BusRepository busRepository;

    @Override
    @Transactional
    public BusRouteResponseDTO createRoute(CreateBusRouteRequestDTO req) {
        if (busRouteRepository.findByRouteCode(req.getRouteCode()).isPresent()) {
            throw new IllegalArgumentException("Route already exists: " + req.getRouteCode());
        }

        BusRoute route = new BusRoute();
        route.setRouteCode(req.getRouteCode());
        route.setRouteName(req.getRouteName());
        route.setFromStop(req.getFromStop());
        route.setToStop(req.getToStop());
        route.setEstimatedDuration(req.getEstimatedDuration());
        route.setActive(true);
        return toRouteResponse(busRouteRepository.save(route));
    }

    @Override
    public List<BusRouteResponseDTO> getAllRoutes() {
        return busRouteRepository.findAll().stream().map(this::toRouteResponse).collect(Collectors.toList());
    }

    @Override
    public List<BusRouteResponseDTO> getAvailableRoutes() {
        return busRouteRepository.findByActiveTrueOrderByRouteCodeAsc().stream()
                .filter(route -> !getAvailableBusesByRoute(route.getId()).isEmpty())
                .map(this::toRouteResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public BusResponseDTO createBus(CreateBusRequestDTO req) {
        BusRoute route = busRouteRepository.findById(req.getRouteId())
                .orElseThrow(() -> new ResourceNotFoundException("Bus route not found: " + req.getRouteId()));

        if (busRepository.findByBusNumber(req.getBusNumber()).isPresent()) {
            throw new IllegalArgumentException("Bus already exists: " + req.getBusNumber());
        }

        Bus bus = new Bus();
        bus.setBusRoute(route);
        bus.setBusNumber(req.getBusNumber());
        bus.setCapacity(req.getCapacity());
        bus.setOccupiedSeats(0);
        bus.setActive(true);
        return toBusResponse(busRepository.save(bus));
    }

    @Override
    public List<BusResponseDTO> getAllBuses() {
        return busRepository.findByActiveTrueOrderByBusNumberAsc().stream().map(this::toBusResponse).collect(Collectors.toList());
    }

    @Override
    public List<BusResponseDTO> getAvailableBuses() {
        return busRepository.findAvailableBuses().stream().map(this::toBusResponse).collect(Collectors.toList());
    }

    @Override
    public List<BusResponseDTO> getAvailableBusesByRoute(Long routeId) {
        return busRepository.findAvailableBusesByRoute(routeId).stream().map(this::toBusResponse).collect(Collectors.toList());
    }

    @Override
    public Bus getBusById(Long id) {
        return busRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bus not found: " + id));
    }

    @Override
    @Transactional
    public void allocateSeat(Long busId) {
        Bus bus = getBusById(busId);
        if (!bus.isActive()) {
            throw new IllegalStateException("Bus is not active: " + bus.getBusNumber());
        }
        if (bus.getOccupiedSeats() >= bus.getCapacity()) {
            throw new IllegalStateException("Bus is full: " + bus.getBusNumber());
        }
        bus.setOccupiedSeats(bus.getOccupiedSeats() + 1);
        busRepository.save(bus);
    }

    @Override
    @Transactional
    public void releaseSeat(Long busId) {
        Bus bus = getBusById(busId);
        if (bus.getOccupiedSeats() > 0) {
            bus.setOccupiedSeats(bus.getOccupiedSeats() - 1);
            busRepository.save(bus);
        }
    }

    private BusRouteResponseDTO toRouteResponse(BusRoute route) {
        int totalBuses = busRepository.findByBusRoute_IdOrderByBusNumberAsc(route.getId()).size();
        int availableBuses = busRepository.findAvailableBusesByRoute(route.getId()).size();
        return BusRouteResponseDTO.builder()
                .id(route.getId())
                .routeCode(route.getRouteCode())
                .routeName(route.getRouteName())
                .fromStop(route.getFromStop())
                .toStop(route.getToStop())
                .estimatedDuration(route.getEstimatedDuration())
                .active(route.isActive())
                .totalBuses(totalBuses)
                .availableBuses(availableBuses)
                .build();
    }

    private BusResponseDTO toBusResponse(Bus bus) {
        return BusResponseDTO.builder()
                .id(bus.getId())
                .routeId(bus.getBusRoute().getId())
                .routeCode(bus.getBusRoute().getRouteCode())
                .routeName(bus.getBusRoute().getRouteName())
                .busNumber(bus.getBusNumber())
                .capacity(bus.getCapacity())
                .occupiedSeats(bus.getOccupiedSeats())
                .availableSeats(bus.getAvailableSeats())
                .active(bus.isActive())
                .full(bus.isFull())
                .build();
    }
}