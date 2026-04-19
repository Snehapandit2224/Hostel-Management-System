package com.hms.dto.response;
import lombok.*;
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class BedResponseDTO {
    private Long id;
    private String bedLabel;
    private String status;
    private Long roomId;
    private String roomNumber;
    private String occupantName;
    private String occupantUsn;
}
