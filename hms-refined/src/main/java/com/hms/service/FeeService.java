package com.hms.service;

import com.hms.dto.request.InitiatePaymentRequestDTO;
import com.hms.dto.response.FeePaymentResponseDTO;
import java.util.List;

public interface FeeService {
    FeePaymentResponseDTO initiatePayment(String username, InitiatePaymentRequestDTO request);
    /**
     * SECURITY FIX: Get payment by ID with ownership verification.
     * @param id Payment ID
     * @param studentUsername Current student username for ownership check
     * @return FeePaymentResponseDTO if student owns this payment
     * @throws UnauthorizedAccessException if student does not own this payment
     */
    FeePaymentResponseDTO getPaymentById(Long id, String studentUsername);
    List<FeePaymentResponseDTO> getMyPayments(String username);
    List<FeePaymentResponseDTO> getPaymentsByStatus(String status);
    FeePaymentResponseDTO verifyPayment(Long id, String wardenUsername);
    List<FeePaymentResponseDTO> getAllPayments();
}
