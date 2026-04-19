package com.hms.adapter;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hms.factory.PaymentProcessor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * ============================================================
 * ADAPTER PATTERN (Structural) – Adapter
 * ============================================================
 *
 * PROBLEM:
 *   ExternalRazorpayGateway has an incompatible interface:
 *     - Amount in paise, not BigDecimal rupees
 *     - Returns a JSON string response, not a plain transaction ID
 *     - Verification method name differs from our standard
 *
 * SOLUTION:
 *   RazorpayPaymentAdapter wraps ExternalRazorpayGateway and exposes
 *   the PaymentProcessor interface that our system expects.
 *
 *   Our services NEVER know they are talking to Razorpay specifically —
 *   they only depend on the PaymentProcessor interface (DIP).
 *
 * SINGLETON: @Component makes this a Spring-managed singleton bean.
 *   The adapter is injected into FeeServiceImpl rather than instantiated
 *   with `new` — this is more testable and aligned with DIP.
 *
 * PRINCIPLE: SRP – adapter's only job is interface translation.
 * PRINCIPLE: OCP – switching to Stripe means writing a StripePaymentAdapter;
 *   nothing else in our codebase changes.
 */
@Component
@Slf4j
public class RazorpayPaymentAdapter implements PaymentProcessor {

    /** The incompatible external gateway (the Adaptee) */
    private final ExternalRazorpayGateway razorpay;
    private final ObjectMapper objectMapper;

    // Constructor injection — makes this testable (can mock ExternalRazorpayGateway)
    public RazorpayPaymentAdapter() {
        this.razorpay = new ExternalRazorpayGateway();
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Adapter: converts BigDecimal rupees → paise, calls external API,
     * parses JSON response → extracts plain transaction ID.
     *
     * This is the core adaptation logic: incompatible type + format conversion.
     */
    @Override
    public String processPayment(BigDecimal amount, String metadata) {
        log.info("[Adapter→Razorpay] Delegating payment of ₹{}", amount);

        // Adaptation #1: Convert rupees to paise (external API expects paise)
        int amountInPaise = amount.multiply(BigDecimal.valueOf(100)).intValue();

        // Call the incompatible external API
        String rawResponse = razorpay.initiateCharge(amountInPaise, "INR", metadata);

        // Adaptation #2: Parse JSON response → extract plain transaction ID
        try {
            JsonNode node = objectMapper.readTree(rawResponse);
            String paymentId = node.path("razorpay_payment_id").asText();
            log.info("[Adapter→Razorpay] Extracted payment ID: {}", paymentId);
            return paymentId;   // Our system expects a plain string
        } catch (Exception e) {
            log.error("[Adapter→Razorpay] Failed to parse response: {}", rawResponse, e);
            return "RAZORPAY-PARSE-ERROR";
        }
    }

    /**
     * Adapter: maps our verifyTransaction(id) → external checkPaymentStatus(id).
     * Method name translation is part of the adaptation.
     */
    @Override
    public boolean verifyTransaction(String transactionId) {
        log.info("[Adapter→Razorpay] Verifying transaction: {}", transactionId);
        // Adaptation #3: Translate method name/semantics to what the external API expects
        return razorpay.checkPaymentStatus(transactionId);
    }

    @Override
    public String getProcessorName() {
        return "RAZORPAY";
    }
}
