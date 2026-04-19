package com.hms.dto.response;
import lombok.*;
import java.time.LocalDateTime;
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ComplaintResponseDTO {
    private Long id;
    private Long studentId;
    private String studentName;
    private String title;
    private String description;
    private String category;
    private String priority;
    private String status;
    private String location;
    private String validatedByName;
    private LocalDateTime validatedAt;
    private String rejectionReason;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
