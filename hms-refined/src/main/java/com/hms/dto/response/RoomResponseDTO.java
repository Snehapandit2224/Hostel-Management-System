package com.hms.dto.response;
import lombok.*;
import java.util.List;
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class RoomResponseDTO {
    private Long id;
    private String roomNumber;
    private String block;
    private int floor;
    private int capacity;
    private int occupiedBeds;
    private String roomType;
    private String status;
    private List<BedResponseDTO> beds;
}
