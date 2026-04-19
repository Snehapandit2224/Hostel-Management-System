package com.hms.dto.request;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;
@Data
public class InitiatePaymentRequestDTO {
    public Long paymentId;
    @NotNull @DecimalMin("1.00") public BigDecimal amount;
    @NotBlank public String feeType;          // HOSTEL_FEE | MESS_FEE | BUS_PASS_FEE
    @NotBlank public String paymentMethod;    // CARD | UPI | NET_BANKING | RAZORPAY
    @NotBlank public String paymentMetadata;  // card token, UPI VPA, bank code
    public String semester;
}
