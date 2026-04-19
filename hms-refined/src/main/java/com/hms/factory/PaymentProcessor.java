package com.hms.factory;

import java.math.BigDecimal;

/**
 * ============================================================
 * FACTORY METHOD PATTERN (Creational) – Product Interface
 * ============================================================
 *
 * All payment processors implement this interface.
 * The factory returns this abstraction, so the calling code (FeeService)
 * never knows the concrete type.
 *
 * PRINCIPLE: OCP – add a new payment method (e.g. CRYPTO, WALLET) by:
 *   1. Creating a new PaymentProcessor implementation
 *   2. Adding it to PaymentProcessorFactory
 *   ...without touching FeeService at all.
 *
 * PRINCIPLE: DIP – FeeService depends on PaymentProcessor (interface),
 *   not on CardPaymentProcessor or UpiPaymentProcessor (concretions).
 */
public interface PaymentProcessor {

    /**
     * Process a payment and return an external transaction ID.
     *
     * @param amount   amount to charge
     * @param metadata payment-method-specific data (card token, UPI VPA, etc.)
     * @return external transaction reference ID
     */
    String processPayment(BigDecimal amount, String metadata);

    /**
     * Verify whether a previously initiated transaction succeeded.
     *
     * @param transactionId the ID returned by processPayment
     * @return true if payment is confirmed successful
     */
    boolean verifyTransaction(String transactionId);

    /** Human-readable name for this processor */
    String getProcessorName();
}
