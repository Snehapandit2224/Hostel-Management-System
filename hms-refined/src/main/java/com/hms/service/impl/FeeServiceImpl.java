package com.hms.service.impl;

import com.hms.adapter.RazorpayPaymentAdapter;
import com.hms.dto.request.InitiatePaymentRequestDTO;
import com.hms.dto.response.FeePaymentResponseDTO;
import com.hms.entity.FeePayment;
import com.hms.entity.Student;
import com.hms.entity.Warden;
import com.hms.exception.InvalidPaymentMethodException;
import com.hms.exception.UnauthorizedAccessException;
import com.hms.exception.InvalidStatusTransitionException;
import com.hms.exception.ResourceNotFoundException;
import com.hms.factory.PaymentProcessor;
import com.hms.factory.PaymentProcessorFactory;
import com.hms.observer.EventPayload;
import com.hms.observer.EventPublisher;
import com.hms.observer.HmsEvent;
import com.hms.repository.FeePaymentRepository;
import com.hms.repository.StudentRepository;
import com.hms.repository.WardenRepository;
import com.hms.service.FeeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * FeeServiceImpl
 *
 * Factory Method Pattern:
 *   resolveProcessor(method) uses PaymentProcessorFactory (Map-based, OCP-compliant)
 *   for standard methods, or injects RazorpayPaymentAdapter for external gateway.
 *   FeeService only depends on the PaymentProcessor interface (DIP).
 *
 * Adapter Pattern:
 *   When method = "RAZORPAY", RazorpayPaymentAdapter wraps the
 *   incompatible ExternalRazorpayGateway. Our code never knows the difference.
 *
 * Observer Pattern:
 *   Payment status changes publish events → NotificationObserver persists alerts.
 *
 * OCP: Adding a new payment method = add a class + one line in factory. Zero changes here.
 *
 * SINGLETON: Spring manages one FeeServiceImpl instance; all its dependencies are singletons too.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class FeeServiceImpl implements FeeService {

    private final FeePaymentRepository feeRepo;
    private final StudentRepository studentRepo;
    private final WardenRepository wardenRepo;
    private final PaymentProcessorFactory processorFactory;  // Factory Pattern – injected (DIP)
    private final RazorpayPaymentAdapter razorpayAdapter;    // Adapter Pattern – injected as Spring bean
    private final EventPublisher eventPublisher;

    @Override
    @Transactional
    public FeePaymentResponseDTO initiatePayment(String username, InitiatePaymentRequestDTO req) {
        Student student = getStudent(username);

        // ── Factory + Adapter: resolve the right processor ──
        PaymentProcessor processor = resolveProcessor(req.getPaymentMethod());
        log.info("[Fee] Using payment processor: {}", processor.getProcessorName());

        FeePayment payment = resolvePaymentRecordForAttempt(student, req);
        payment.setStudent(student);
        payment.setAmount(req.getAmount());
        payment.setFeeType(req.getFeeType());
        payment.setSemester(req.getSemester());
        payment.setPaymentMethod(req.getPaymentMethod().toUpperCase());
        payment.setStatus(FeePayment.PaymentStatus.PROCESSING);
        payment.setDueDate(LocalDate.now().plusDays(30));
        payment.setFailureReason(null);
        FeePayment saved = feeRepo.save(payment);

        // Observer: notify student that payment is processing
        eventPublisher.publish(HmsEvent.PAYMENT_INITIATED, EventPayload.builder()
                .entityId(saved.getId())
                .recipientId(student.getId())
                .message("Payment of ₹" + req.getAmount() + " is being processed via " + req.getPaymentMethod())
                .referenceType("FEE")
                .build());

        // ── Delegate to processor (Factory result OR Adapter result) ──
        try {
            String txnId = processor.processPayment(req.getAmount(), req.getPaymentMetadata());
            boolean success = processor.verifyTransaction(txnId);

            if (success) {
                saved.setTransactionId(txnId);
                saved.setStatus(FeePayment.PaymentStatus.SUCCESS);
                saved.setPaidAt(LocalDate.now());
                saved.setReceiptNumber("RCP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());

                eventPublisher.publish(HmsEvent.PAYMENT_SUCCESS, EventPayload.builder()
                        .entityId(saved.getId())
                        .recipientId(student.getId())
                        .message("Payment of ₹" + req.getAmount() + " successful! Receipt: " + saved.getReceiptNumber())
                        .referenceType("FEE")
                        .build());
            } else {
                saved.setStatus(FeePayment.PaymentStatus.FAILED);
                saved.setFailureReason("Transaction verification failed for ID: " + txnId);

                eventPublisher.publish(HmsEvent.PAYMENT_FAILED, EventPayload.builder()
                        .entityId(saved.getId())
                        .recipientId(student.getId())
                        .message("Payment of ₹" + req.getAmount() + " failed. Please retry.")
                        .referenceType("FEE")
                        .build());
            }
        } catch (Exception e) {
            log.error("[Fee] Payment processing error: {}", e.getMessage(), e);
            saved.setStatus(FeePayment.PaymentStatus.FAILED);
            saved.setFailureReason(e.getMessage());
        }

        return toResponse(feeRepo.save(saved));
    }

    /**
     * Reuse existing outstanding dues for the same obligation to avoid duplicate fee rows.
     */
    private FeePayment resolvePaymentRecordForAttempt(Student student, InitiatePaymentRequestDTO req) {
        if (req.getPaymentId() != null) {
            FeePayment selected = getPayment(req.getPaymentId());
            if (!selected.getStudent().getId().equals(student.getId())) {
                throw new UnauthorizedAccessException("You can only pay your own pending fees");
            }
            if (selected.getStatus() == FeePayment.PaymentStatus.SUCCESS
                    || selected.getStatus() == FeePayment.PaymentStatus.VERIFIED
                    || selected.getStatus() == FeePayment.PaymentStatus.PROCESSING) {
                throw new InvalidStatusTransitionException(
                        "Selected fee record is not payable in current status: " + selected.getStatus());
            }
            return selected;
        }

        return feeRepo.findByStudent(student).stream()
                .filter(f -> f.getFeeType().equalsIgnoreCase(req.getFeeType()))
                .filter(f -> Objects.equals(f.getSemester(), req.getSemester()))
                .filter(f -> f.getStatus() == FeePayment.PaymentStatus.PENDING
                        || f.getStatus() == FeePayment.PaymentStatus.FAILED
                        || f.getStatus() == FeePayment.PaymentStatus.OVERDUE)
                .max(Comparator.comparing(FeePayment::getCreatedAt))
                .orElseGet(FeePayment::new);
    }

    @Override
    public FeePaymentResponseDTO getPaymentById(Long id, String studentUsername) {
        FeePayment payment = getPayment(id);
        Student student = getStudent(studentUsername);
        
        // SECURITY FIX: Verify student owns this payment
        if (!payment.getStudent().getId().equals(student.getId())) {
            throw new UnauthorizedAccessException(
                    "You do not have permission to access this payment. "
                    + "Payment belongs to student: " + payment.getStudent().getUsername());
        }
        
        return toResponse(payment);
    }

    @Override
    public List<FeePaymentResponseDTO> getMyPayments(String username) {
        Student student = getStudent(username);
        return feeRepo.findByStudentOrderByCreatedAtDesc(student).stream()
                .map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    public List<FeePaymentResponseDTO> getPaymentsByStatus(String status) {
        FeePayment.PaymentStatus ps;
        try {
            ps = FeePayment.PaymentStatus.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new InvalidPaymentMethodException("Unknown payment status: " + status);
        }
        return feeRepo.findByStatus(ps).stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public FeePaymentResponseDTO verifyPayment(Long id, String wardenUsername) {
        FeePayment payment = getPayment(id);
        Warden warden = wardenRepo.findByUsername(wardenUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Warden not found: " + wardenUsername));

        if (payment.getStatus() != FeePayment.PaymentStatus.SUCCESS) {
            throw new InvalidStatusTransitionException(
                    "Only SUCCESS payments can be verified. Current status: " + payment.getStatus());
        }
        payment.setStatus(FeePayment.PaymentStatus.VERIFIED);
        payment.setVerifiedBy(warden);
        payment.setVerifiedAt(LocalDateTime.now());
        FeePayment saved = feeRepo.save(payment);

        eventPublisher.publish(HmsEvent.PAYMENT_VERIFIED, EventPayload.builder()
                .entityId(saved.getId())
                .recipientId(payment.getStudent().getId())
                .message("Your payment of ₹" + payment.getAmount() + " has been verified.")
                .referenceType("FEE")
                .build());

        return toResponse(saved);
    }

    @Override
    public List<FeePaymentResponseDTO> getAllPayments() {
        return feeRepo.findAll().stream().map(this::toResponse).collect(Collectors.toList());
    }

    // ── Private helpers ─────────────────────────────────────

    /**
     * Factory + Adapter resolution point.
     *
     * - For standard methods (CARD, UPI, NET_BANKING): delegate to factory (Map-based, OCP).
     * - For RAZORPAY: inject the Spring-managed Adapter bean (Adapter Pattern).
     *
     * This is the single place where Factory and Adapter patterns intersect.
     * Adding a new gateway = add its adapter + register here or in factory.
     */
    private PaymentProcessor resolveProcessor(String method) {
        if (method == null || method.isBlank()) {
            throw new InvalidPaymentMethodException("Payment method must not be blank");
        }
        if ("RAZORPAY".equalsIgnoreCase(method)) {
            // ADAPTER PATTERN: wraps the incompatible ExternalRazorpayGateway
            // Spring injects this as a singleton bean (DIP + Singleton)
            return razorpayAdapter;
        }
        // FACTORY PATTERN: Map-based, returns CARD / UPI / NET_BANKING processor
        return processorFactory.getProcessor(method);
    }

    private FeePaymentResponseDTO toResponse(FeePayment f) {
        return FeePaymentResponseDTO.builder()
                .id(f.getId())
                .studentId(f.getStudent().getId())
                .studentName(f.getStudent().getFullName())
                .amount(f.getAmount())
                .feeType(f.getFeeType())
                .category(f.getCategory().name())
                .semester(f.getSemester())
                .paymentMethod(f.getPaymentMethod())
                .transactionId(f.getTransactionId())
                .status(f.getStatus().name())
                .dueDate(f.getDueDate())
                .paidAt(f.getPaidAt())
                .receiptNumber(f.getReceiptNumber())
                .verifiedByName(f.getVerifiedBy() != null ? f.getVerifiedBy().getFullName() : null)
                .verifiedAt(f.getVerifiedAt())
                .failureReason(f.getFailureReason())
                .createdAt(f.getCreatedAt())
                .build();
    }

    private FeePayment getPayment(Long id) {
        return feeRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found: " + id));
    }

    private Student getStudent(String username) {
        return studentRepo.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + username));
    }
}
