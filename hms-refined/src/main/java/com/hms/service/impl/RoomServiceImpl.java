package com.hms.service.impl;

import com.hms.dto.request.CreateBedRequestDTO;
import com.hms.dto.request.CreateRoomRequestDTO;
import com.hms.dto.request.EvictOccupantRequestDTO;
import com.hms.dto.response.BedResponseDTO;
import com.hms.dto.response.OccupantResponseDTO;
import com.hms.dto.response.RoomResponseDTO;
import com.hms.entity.Bed;
import com.hms.entity.HostelApplication;
import com.hms.entity.Room;
import com.hms.entity.Student;
import com.hms.exception.ResourceNotFoundException;
import com.hms.repository.BedRepository;
import com.hms.repository.HostelApplicationRepository;
import com.hms.repository.RoomRepository;
import com.hms.service.RoomService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * RoomServiceImpl
 * SRP: Only room/bed CRUD and status management.
 * Actual student–bed assignment happens in ApplicationService (allocation flow).
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RoomServiceImpl implements RoomService {

    private static final BigDecimal SINGLE_ROOM_FEE = new BigDecimal("60000.00");
    private static final BigDecimal DOUBLE_ROOM_FEE = new BigDecimal("50000.00");
    private static final BigDecimal TRIPLE_ROOM_FEE = new BigDecimal("40000.00");

    private final RoomRepository roomRepository;
    private final BedRepository bedRepository;
    private final HostelApplicationRepository applicationRepository;

    @Override
    @Transactional
    public RoomResponseDTO createRoom(CreateRoomRequestDTO req) {
        if (roomRepository.findByRoomNumber(req.getRoomNumber()).isPresent()) {
            throw new IllegalArgumentException("Room " + req.getRoomNumber() + " already exists");
        }
        Room room = new Room();
        room.setRoomNumber(req.getRoomNumber());
        room.setBlock(req.getBlock());
        room.setFloor(req.getFloor());
        room.setCapacity(req.getCapacity());
        room.setRoomType(Room.RoomType.valueOf(req.getRoomType().toUpperCase()));
        room.setStatus(Room.RoomStatus.AVAILABLE);
        Room saved = roomRepository.save(room);

        // Auto-provision beds so allocation can start immediately for the new room.
        for (int i = 1; i <= saved.getCapacity(); i++) {
            Bed bed = new Bed();
            bed.setRoom(saved);
            bed.setBedLabel("BED-" + i);
            bed.setStatus(Bed.BedStatus.AVAILABLE);
            bedRepository.save(bed);
        }

        log.info("[Room] Created room: {} with {} auto-generated beds", saved.getRoomNumber(), saved.getCapacity());
        return toRoomResponse(saved);
    }

    @Override
    @Transactional
    public BedResponseDTO addBed(Long roomId, CreateBedRequestDTO req) {
        Room room = getRoom(roomId);
        long existingBeds = bedRepository.findByRoomId(roomId).size();
        if (existingBeds >= room.getCapacity()) {
            throw new IllegalArgumentException(
                    "Room " + room.getRoomNumber() + " is at full bed capacity (" + room.getCapacity() + ")");
        }
        Bed bed = new Bed();
        bed.setRoom(room);
        bed.setBedLabel(req.getBedLabel());
        bed.setStatus(Bed.BedStatus.AVAILABLE);
        Bed saved = bedRepository.save(bed);
        log.info("[Bed] Added bed {} to room {}", saved.getBedLabel(), room.getRoomNumber());
        return toBedResponse(saved);
    }

    @Override
    public RoomResponseDTO getRoomById(Long id) {
        return toRoomResponse(getRoom(id));
    }

    @Override
    public List<RoomResponseDTO> getAllRooms() {
        return roomRepository.findAll().stream().map(this::toRoomResponse).collect(Collectors.toList());
    }

    @Override
    public List<RoomResponseDTO> getRoomsWithAvailableBeds() {
        return roomRepository.findRoomsWithAvailableBeds().stream()
                .map(this::toRoomResponse).collect(Collectors.toList());
    }

    @Override
    public List<RoomResponseDTO> getRoomsByBlock(String block) {
        return roomRepository.findByBlock(block).stream()
                .map(this::toRoomResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void updateRoomStatus(Long roomId, String status) {
        Room room = getRoom(roomId);
        room.setStatus(Room.RoomStatus.valueOf(status.toUpperCase()));
        roomRepository.save(room);
    }

    @Override
    public Room updateRoomStatusAndReturn(Long roomId, String status) {
        Room room = getRoom(roomId);
        room.setStatus(Room.RoomStatus.valueOf(status.toUpperCase()));
        return roomRepository.save(room);
    }

    @Override
    public RoomResponseDTO getRoomByNumber(String roomNumber) {
        return toRoomResponse(roomRepository.findByRoomNumber(roomNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found: " + roomNumber)));
    }

    @Override
    public List<OccupantResponseDTO> getOccupants(Long roomId) {
        Room room = getRoom(roomId);
        return room.getBeds().stream()
                .filter(b -> b.getStatus() == Bed.BedStatus.OCCUPIED && b.getOccupant() != null)
                .map(b -> {
                    Student occupant = b.getOccupant();
                    return OccupantResponseDTO.builder()
                            .studentId(occupant.getId())
                            .bedId(b.getId())
                            .bedLabel(b.getBedLabel())
                            .studentName(occupant.getFullName())
                            .username(occupant.getUsername())
                            .email(occupant.getEmail())
                            .build();
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public RoomResponseDTO evictOccupant(Long roomId, EvictOccupantRequestDTO request) {
        Room room = getRoom(roomId);
        Bed bed = bedRepository.findById(request.getBedId())
                .orElseThrow(() -> new ResourceNotFoundException("Bed not found with id: " + request.getBedId()));
        
        if (!bed.getRoom().getId().equals(roomId)) {
            throw new IllegalArgumentException("Bed does not belong to this room");
        }
        
        if (bed.getStatus() != Bed.BedStatus.OCCUPIED || bed.getOccupant() == null) {
            throw new IllegalArgumentException("Bed is not currently occupied");
        }
        
        Student occupant = bed.getOccupant();
        
        // Find and revert the application
        List<HostelApplication> applications = applicationRepository.findByStudent(occupant);
        for (HostelApplication app : applications) {
            if (app.getAllocatedBed() != null && app.getAllocatedBed().getId().equals(bed.getId())) {
                // Revert application back to APPROVED state (before allocation)
                app.setAllocatedBed(null);
                app.setAllocatedRoom(null);
                app.setStatus(HostelApplication.ApplicationStatus.APPROVED);
                applicationRepository.save(app);
                log.info("[Eviction] Application {} reverted to APPROVED status", app.getId());
                break;
            }
        }
        
        // Detach student from bed
        bed.setOccupant(null);
        bed.setStatus(Bed.BedStatus.AVAILABLE);
        bedRepository.save(bed);
        
        // Update student's allocation
        occupant.setAllocatedBed(null);
        
        // Update room status based on request
        room.setStatus(Room.RoomStatus.valueOf(request.getNewRoomStatus().toUpperCase()));
        room = roomRepository.save(room);
        
        log.info("[Eviction] Student {} evicted from bed {} in room {}. Reason: {}", 
                occupant.getUsername(), bed.getBedLabel(), room.getRoomNumber(), request.getReason());
        
        return toRoomResponse(room);
    }

    // ── Mapping helpers ─────────────────────────────────────

    public RoomResponseDTO toRoomResponse(Room r) {
        List<BedResponseDTO> bedResponses = r.getBeds().stream()
                .map(this::toBedResponse).collect(Collectors.toList());
        return RoomResponseDTO.builder()
                .id(r.getId())
                .roomNumber(r.getRoomNumber())
                .block(r.getBlock())
                .floor(r.getFloor())
                .capacity(r.getCapacity())
                .occupiedBeds(r.getOccupiedBedCount())
                .availableBeds(Math.max(r.getCapacity() - r.getOccupiedBedCount(), 0))
                .allocationFee(getAccommodationFeeForRoom(r))
                .roomType(r.getRoomType().name())
                .status(r.getStatus().name())
                .beds(bedResponses)
                .build();
    }

    public BedResponseDTO toBedResponse(Bed b) {
        String occupantName = (b.getOccupant() != null) ? b.getOccupant().getFullName() : null;
        String occupantUsn  = (b.getOccupant() != null) ? b.getOccupant().getUsn()  : null;
        return BedResponseDTO.builder()
                .id(b.getId())
                .bedLabel(b.getBedLabel())
                .status(b.getStatus().name())
                .roomId(b.getRoom().getId())
                .roomNumber(b.getRoom().getRoomNumber())
                .occupantName(occupantName)
                .occupantUsn(occupantUsn)
                .build();
    }

    private Room getRoom(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with id: " + id));
    }

    private BigDecimal getAccommodationFeeForRoom(Room room) {
        if (room.getRoomType() == null) {
            return TRIPLE_ROOM_FEE;
        }
        return switch (room.getRoomType()) {
            case SINGLE -> SINGLE_ROOM_FEE;
            case DOUBLE -> DOUBLE_ROOM_FEE;
            case TRIPLE -> TRIPLE_ROOM_FEE;
        };
    }
}
