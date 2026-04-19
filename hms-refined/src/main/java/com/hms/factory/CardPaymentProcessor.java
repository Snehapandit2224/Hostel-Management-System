package com.hms.factory;

import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * ============================================================
 * FACTORY METHOD PATTERN – Concrete Product: Card Payment
 * ============================================================
 *
 * Handles Credit / Debit card processing.
 * In production, this would delegate to a real gateway (Razorpay, Stripe).
 * Here we simulate success with a UUID transaction ID.
 *
 * ADAPTER PATTERN NOTE:
 *   If integrating a 3rd-party SDK with an incompatible interface,
 *   we wrap it via ExternalPaymentGatewayAdapter (see adapter package).
 */
@Slf4j
public class CardPaymentProcessor implements PaymentProcessor {

    @Override
    public String processPayment(BigDecimal amount, String metadata) {
        // metadata = tokenized card reference (PCI-compliant; never raw card data)
        log.info("[Card] Processing card payment of ₹{} with token: {}", amount, metadata);

        // Simulate gateway call — replace with real SDK in production
        String txnId = "CARD-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
        log.info("[Card] Transaction initiated: {}", txnId);
        return txnId;
    }

    @Override
    public boolean verifyTransaction(String transactionId) {
        log.info("[Card] Verifying transaction: {}", transactionId);
        // Simulate: all CARD- prefixed transactions are "successful"
        return transactionId != null && transactionId.startsWith("CARD-");
    }

    @Override
    public String getProcessorName() {
        return "CARD";
    }
}
