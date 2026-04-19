package com.hms.repository;

import com.hms.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {

    Optional<Room> findByRoomNumber(String roomNumber);

    List<Room> findByBlock(String block);

    List<Room> findByStatus(Room.RoomStatus status);

    List<Room> findByBlockAndRoomType(String block, Room.RoomType roomType);

    /** Rooms that have at least one available bed */
    @Query("SELECT r FROM Room r JOIN r.beds b WHERE b.status = 'AVAILABLE' AND r.status != 'UNDER_MAINTENANCE' GROUP BY r.id")
    List<Room> findRoomsWithAvailableBeds();

    @Query("SELECT r FROM Room r JOIN r.beds b WHERE b.status = 'AVAILABLE' AND r.block = :block GROUP BY r.id")
    List<Room> findAvailableRoomsByBlock(@Param("block") String block);
}
