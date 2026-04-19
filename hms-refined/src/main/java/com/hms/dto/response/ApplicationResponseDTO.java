package com.hms.dto.response;

import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * ApplicationResponseDTO – UI-friendly DTO for hostel application data.
 * FRONTEND-READINESS: includes all fields a dashboard or detail page needs.
 */
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ApplicationResponseDTO {
    private Long id;
    private Long studentId;
    private String studentName;
    private String studentUsn;
    private String status;
    private String preferredBlock;
    private String preferredRoomType;
    private Long selectedRoomId;
    private String selectedRoomNumber;
    private String selectedRoomType;
    private BigDecimal selectedRoomAllocationFee;
    private Long allocatedRoomId;
    private String allocatedRoomNumber;
    private String allocatedRoomType;
    private Long allocatedBedId;
    private String allocatedBedLabel;
    private String reviewedByName;
    private LocalDateTime reviewedAt;   // AUDIT: when review happened
    private String rejectionReason;
    private String remarks;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private BigDecimal dues;  // Outstanding fees (compulsory + conditional - paid)
}
