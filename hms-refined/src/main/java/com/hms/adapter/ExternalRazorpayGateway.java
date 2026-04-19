package com.hms.adapter;

import java.math.BigDecimal;

/**
 * ============================================================
 * ADAPTER PATTERN (Structural) – Adaptee (3rd-party interface)
 * ============================================================
 *
 * Simulates an external payment gateway SDK with an incompatible API.
 * In a real project, this would be the vendor-provided class
 * (e.g. RazorpayClient, StripeClient) whose interface we cannot change.
 *
 * We CANNOT modify this class (it's "external").
 */
public class ExternalRazorpayGateway {

    /**
     * External gateway uses a completely different signature:
     *   - amount in paise (not rupees)
     *   - returns a Map-like response string, not a plain txn ID
     */
    public String initiateCharge(int amountInPaise, String currency, String source) {
        // Simulates external API call
        System.out.println("[Razorpay] Initiating charge: ₹" + amountInPaise / 100.0
                + " (" + currency + ") from source: " + source);
        return "{\"razorpay_payment_id\":\"pay_" +
                java.util.UUID.randomUUID().toString().substring(0, 8).toUpperCase() +
                "\",\"status\":\"captured\"}";
    }

    public boolean checkPaymentStatus(String razorpayPaymentId) {
        // Simulates polling Razorpay for status
        System.out.println("[Razorpay] Checking status for: " + razorpayPaymentId);
        return razorpayPaymentId != null && !razorpayPaymentId.isEmpty();
    }
}
