package com.hms.dto.response;
import lombok.*;
import java.time.LocalDateTime;
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class MaintenanceTaskResponseDTO {
    private Long id;
    private Long complaintId;
    private String complaintTitle;
    private String complaintCategory;
    private String location;
    private String assignedToName;
    private Long assignedToId;
    private String assignedByName;
    private String status;
    private String workNotes;
    private String qualityCheckRemarks;
    private LocalDateTime acknowledgedAt;
    private LocalDateTime completedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
