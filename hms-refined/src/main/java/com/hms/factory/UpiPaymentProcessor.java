package com.hms.factory;

import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * FACTORY METHOD PATTERN – Concrete Product: UPI Payment
 * Handles UPI VPA-based payments (Google Pay, PhonePe, Paytm, etc.)
 */
@Slf4j
public class UpiPaymentProcessor implements PaymentProcessor {

    @Override
    public String processPayment(BigDecimal amount, String metadata) {
        // metadata = UPI Virtual Payment Address (e.g. student@okhdfcbank)
        log.info("[UPI] Processing UPI payment of ₹{} to VPA: {}", amount, metadata);

        String txnId = "UPI-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
        log.info("[UPI] Transaction initiated: {}", txnId);
        return txnId;
    }

    @Override
    public boolean verifyTransaction(String transactionId) {
        log.info("[UPI] Verifying transaction: {}", transactionId);
        return transactionId != null && transactionId.startsWith("UPI-");
    }

    @Override
    public String getProcessorName() {
        return "UPI";
    }
}
