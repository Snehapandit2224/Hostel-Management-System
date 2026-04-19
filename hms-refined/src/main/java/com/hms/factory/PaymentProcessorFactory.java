package com.hms.factory;

import com.hms.exception.InvalidPaymentMethodException;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * ============================================================
 * FACTORY METHOD PATTERN (Creational) – Map-based Factory
 * ============================================================
 *
 * IMPROVEMENT: Replaced brittle switch/if-else chain with a
 * Map<String, Supplier<PaymentProcessor>>. Adding a new payment
 * method now requires:
 *   1. Create a new PaymentProcessor implementation
 *   2. Register it in the PROCESSORS map below
 *   — Zero changes to any other class (OCP fully satisfied).
 *
 * SINGLETON: @Component makes this Spring-managed singleton.
 * One factory instance serves the whole application.
 *
 * SRP: Single responsibility = create the right PaymentProcessor.
 * DIP: Callers depend on PaymentProcessor interface, not concretions.
 */
@Component
public class PaymentProcessorFactory {

    /**
     * Registry of all supported payment methods.
     *
     * Supplier<PaymentProcessor> defers instantiation to call time,
     * preserving prototype-like behavior for processors.
     * To add a new method: add one entry here. Nothing else changes.
     */
    private static final Map<String, Supplier<PaymentProcessor>> PROCESSORS = new HashMap<>();

    static {
        PROCESSORS.put("CARD",        CardPaymentProcessor::new);
        PROCESSORS.put("UPI",         UpiPaymentProcessor::new);
        PROCESSORS.put("NET_BANKING", NetBankingPaymentProcessor::new);
        // Future additions — OCP in action:
        // PROCESSORS.put("WALLET", WalletPaymentProcessor::new);
        // PROCESSORS.put("CRYPTO", CryptoPaymentProcessor::new);
    }

    /**
     * Resolve and return the appropriate PaymentProcessor.
     *
     * @param method payment method identifier (case-insensitive)
     * @return a ready-to-use PaymentProcessor
     * @throws InvalidPaymentMethodException if method is unknown
     */
    public PaymentProcessor getProcessor(String method) {
        if (method == null || method.isBlank()) {
            throw new InvalidPaymentMethodException("Payment method cannot be null or blank");
        }

        Supplier<PaymentProcessor> supplier = PROCESSORS.get(method.toUpperCase());
        if (supplier == null) {
            throw new InvalidPaymentMethodException(
                    "Unsupported payment method: '" + method +
                    "'. Supported: " + String.join(", ", PROCESSORS.keySet()));
        }

        return supplier.get();
    }

    /**
     * Check if a method is directly supported by this factory
     * (i.e., without the Adapter for external gateways).
     */
    public boolean supports(String method) {
        return method != null && PROCESSORS.containsKey(method.toUpperCase());
    }
}
