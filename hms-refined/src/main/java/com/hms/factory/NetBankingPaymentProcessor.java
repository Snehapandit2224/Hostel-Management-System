package com.hms.factory;

import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * FACTORY METHOD PATTERN – Concrete Product: Net Banking
 *
 * Demonstrates OCP: this class was added AFTER the factory was written,
 * without modifying CardPaymentProcessor, UpiPaymentProcessor, or FeeService.
 * We only added a new case to PaymentProcessorFactory.
 */
@Slf4j
public class NetBankingPaymentProcessor implements PaymentProcessor {

    @Override
    public String processPayment(BigDecimal amount, String metadata) {
        // metadata = bank code + encrypted credentials token
        log.info("[NetBanking] Processing net banking payment of ₹{} for bank: {}", amount, metadata);

        String txnId = "NB-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
        log.info("[NetBanking] Transaction initiated: {}", txnId);
        return txnId;
    }

    @Override
    public boolean verifyTransaction(String transactionId) {
        log.info("[NetBanking] Verifying transaction: {}", transactionId);
        return transactionId != null && transactionId.startsWith("NB-");
    }

    @Override
    public String getProcessorName() {
        return "NET_BANKING";
    }
}
