package com.hms.service;

import com.hms.dto.request.CreateBedRequestDTO;
import com.hms.dto.request.CreateRoomRequestDTO;
import com.hms.dto.request.EvictOccupantRequestDTO;
import com.hms.dto.response.BedResponseDTO;
import com.hms.dto.response.OccupantResponseDTO;
import com.hms.dto.response.RoomResponseDTO;
import com.hms.entity.Room;
import java.util.List;

public interface RoomService {
    RoomResponseDTO createRoom(CreateRoomRequestDTO request);
    BedResponseDTO addBed(Long roomId, CreateBedRequestDTO request);
    RoomResponseDTO getRoomById(Long id);
    List<RoomResponseDTO> getAllRooms();
    List<RoomResponseDTO> getRoomsWithAvailableBeds();
    List<RoomResponseDTO> getRoomsByBlock(String block);
    void updateRoomStatus(Long roomId, String status);
    Room updateRoomStatusAndReturn(Long roomId, String status);
    RoomResponseDTO getRoomByNumber(String roomNumber);
    List<OccupantResponseDTO> getOccupants(Long roomId);
    RoomResponseDTO evictOccupant(Long roomId, EvictOccupantRequestDTO request);
}
