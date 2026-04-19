package com.hms.dto.response;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class FeePaymentResponseDTO {
    private Long id;
    private Long studentId;
    private String studentName;
    private BigDecimal amount;
    private String feeType;
    private String category;  // COMPULSORY, CONDITIONAL, OPTIONAL
    private String semester;
    private String paymentMethod;
    private String transactionId;
    private String status;
    private LocalDate dueDate;
    private LocalDate paidAt;
    private String receiptNumber;
    private String verifiedByName;
    private LocalDateTime verifiedAt;
    private String failureReason;
    private LocalDateTime createdAt;
}
