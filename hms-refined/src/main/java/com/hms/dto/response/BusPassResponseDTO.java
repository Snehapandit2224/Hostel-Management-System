package com.hms.dto.response;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class BusPassResponseDTO {
    private Long id;
    private Long studentId;
    private String studentName;
    private String studentUsn;
    private Long busId;
    private String busNumber;
    private Long routeId;
    private String routeName;
    private String routeNumber;
    private String fromStop;
    private String toStop;
    private LocalDate validFrom;
    private LocalDate validTo;
    private String status;
    private String passNumber;
    private String approvedByName;
    private LocalDateTime reviewedAt;
    private String remarks;
    private LocalDateTime createdAt;
}
