package com.hms.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * FEE_PAYMENT – Tracks hostel fee payment lifecycle.
 *
 * State Diagram:
 *   PENDING → PROCESSING → SUCCESS / FAILED
 *   SUCCESS → VERIFIED
 *   PENDING → OVERDUE (via scheduled job, future feature)
 *
 * Factory Pattern: paymentMethod drives which PaymentProcessor is used.
 * Adapter Pattern: RAZORPAY method uses RazorpayPaymentAdapter.
 * Observer Pattern: status changes publish events to NotificationObserver.
 *
 * DB-LEVEL INTEGRITY:
 *   - student_id FK non-null.
 *   - @Version for optimistic locking.
 *   - Enum used for status (no magic strings).
 *
 * AUDIT FIELDS: paidAt, verifiedAt, createdAt, updatedAt all tracked.
 */
@Entity
@Table(name = "fee_payments")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class FeePayment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false)
    private String feeType;     // ACCOMMODATION, MESS, MAINTENANCE, BUS_PASS, MISCELLANEOUS

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FeeCategory category = FeeCategory.COMPULSORY;  // COMPULSORY, CONDITIONAL, OPTIONAL

    private String semester;

    /**
     * Factory Pattern — CARD, UPI, NET_BANKING, RAZORPAY, etc.
     * OCP: paymentMethod is a String so new methods can be added without schema change.
     */
    private String paymentMethod;

    /** External gateway transaction reference */
    private String transactionId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus status = PaymentStatus.PENDING;

    private LocalDate dueDate;

    /** Audit: when payment was successfully completed */
    private LocalDate paidAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "verified_by")
    private Warden verifiedBy;

    /** Audit: when warden verified the payment */
    private LocalDateTime verifiedAt;

    private String receiptNumber;

    private String failureReason;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    /** Optimistic lock: prevents concurrent payment state changes. */
    @Version
    private Long version;

    /**
     * ENUM STANDARDIZATION: All payment states are typed enum constants.
     */
    public enum PaymentStatus {
        PENDING, PROCESSING, SUCCESS, FAILED, VERIFIED, OVERDUE
    }

    /**
     * Fee Category: Determines whether fee must be paid for completion.
     * COMPULSORY: Must be paid before application COMPLETION (Accommodation, Mess, Maintenance)
     * CONDITIONAL: Must be paid if student opts (Bus Pass)
     * OPTIONAL: Can be paid anytime (Miscellaneous, Extra charges)
     */
    public enum FeeCategory {
        COMPULSORY, CONDITIONAL, OPTIONAL
    }

    /**
     * Fee Type: Categorizes different hostel fees.
     */
    public enum FeeType {
        ACCOMMODATION,   // Hostel room fee
        MESS,            // Mess/food fee
        MAINTENANCE,     // Maintenance reserve
        BUS_PASS,        // Bus transportation fee
        MISCELLANEOUS    // Other optional fees
    }
}
