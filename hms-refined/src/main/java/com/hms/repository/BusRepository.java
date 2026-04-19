package com.hms.repository;

import com.hms.entity.Bus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BusRepository extends JpaRepository<Bus, Long> {

    Optional<Bus> findByBusNumber(String busNumber);

    List<Bus> findByBusRoute_IdOrderByBusNumberAsc(Long routeId);

    List<Bus> findByBusRoute_IdAndActiveTrueOrderByBusNumberAsc(Long routeId);

    List<Bus> findByActiveTrueOrderByBusNumberAsc();

    @Query("select b from Bus b where b.active = true and b.occupiedSeats < b.capacity order by b.busNumber asc")
    List<Bus> findAvailableBuses();

    @Query("select b from Bus b where b.busRoute.id = :routeId and b.active = true and b.occupiedSeats < b.capacity order by b.busNumber asc")
    List<Bus> findAvailableBusesByRoute(@Param("routeId") Long routeId);
}