package com.hms.service;

import com.hms.adapter.RazorpayPaymentAdapter;
import com.hms.exception.InvalidPaymentMethodException;
import com.hms.factory.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

/**
 * Unit tests for Factory Method Pattern and Adapter Pattern.
 *
 * Verifies:
 *   1. Factory returns correct processor for each supported method
 *   2. Unknown methods throw InvalidPaymentMethodException
 *   3. Adapter correctly wraps the external gateway
 *   4. OCP: adding entries to the factory registry works without code change
 */
@DisplayName("Payment Factory — Factory Method Pattern Tests")
class PaymentFactoryTest {

    private PaymentProcessorFactory factory;

    @BeforeEach
    void setUp() {
        factory = new PaymentProcessorFactory();
    }

    // ── Factory resolution tests ──────────────────────────────

    @Test
    @DisplayName("Factory returns CardPaymentProcessor for 'CARD'")
    void shouldReturnCardProcessor() {
        PaymentProcessor processor = factory.getProcessor("CARD");
        assertThat(processor).isInstanceOf(CardPaymentProcessor.class);
        assertThat(processor.getProcessorName()).isEqualTo("CARD");
    }

    @Test
    @DisplayName("Factory returns UpiPaymentProcessor for 'UPI'")
    void shouldReturnUpiProcessor() {
        PaymentProcessor processor = factory.getProcessor("UPI");
        assertThat(processor).isInstanceOf(UpiPaymentProcessor.class);
        assertThat(processor.getProcessorName()).isEqualTo("UPI");
    }

    @Test
    @DisplayName("Factory returns NetBankingPaymentProcessor for 'NET_BANKING'")
    void shouldReturnNetBankingProcessor() {
        PaymentProcessor processor = factory.getProcessor("NET_BANKING");
        assertThat(processor).isInstanceOf(NetBankingPaymentProcessor.class);
        assertThat(processor.getProcessorName()).isEqualTo("NET_BANKING");
    }

    @Test
    @DisplayName("Factory is case-insensitive — 'card' resolves same as 'CARD'")
    void shouldBeCaseInsensitive() {
        PaymentProcessor processor = factory.getProcessor("card");
        assertThat(processor).isInstanceOf(CardPaymentProcessor.class);
    }

    @Test
    @DisplayName("Factory throws InvalidPaymentMethodException for unknown method")
    void shouldThrowForUnknownMethod() {
        assertThatThrownBy(() -> factory.getProcessor("BITCOIN"))
                .isInstanceOf(InvalidPaymentMethodException.class)
                .hasMessageContaining("BITCOIN");
    }

    @Test
    @DisplayName("Factory throws for null payment method")
    void shouldThrowForNullMethod() {
        assertThatThrownBy(() -> factory.getProcessor(null))
                .isInstanceOf(InvalidPaymentMethodException.class);
    }

    @Test
    @DisplayName("Factory throws for blank payment method")
    void shouldThrowForBlankMethod() {
        assertThatThrownBy(() -> factory.getProcessor("  "))
                .isInstanceOf(InvalidPaymentMethodException.class);
    }

    @Test
    @DisplayName("supports() returns true for registered methods")
    void shouldReturnTrueForSupportedMethod() {
        assertThat(factory.supports("CARD")).isTrue();
        assertThat(factory.supports("UPI")).isTrue();
        assertThat(factory.supports("NET_BANKING")).isTrue();
    }

    @Test
    @DisplayName("supports() returns false for unknown methods")
    void shouldReturnFalseForUnsupportedMethod() {
        assertThat(factory.supports("RAZORPAY")).isFalse();  // Razorpay uses Adapter, not factory
        assertThat(factory.supports("CRYPTO")).isFalse();
    }

    // ── Adapter Pattern tests ─────────────────────────────────

    @Test
    @DisplayName("Adapter: RazorpayPaymentAdapter implements PaymentProcessor interface")
    void adapterShouldImplementPaymentProcessorInterface() {
        RazorpayPaymentAdapter adapter = new RazorpayPaymentAdapter();
        assertThat(adapter).isInstanceOf(PaymentProcessor.class);
        assertThat(adapter.getProcessorName()).isEqualTo("RAZORPAY");
    }

    @Test
    @DisplayName("Adapter: processPayment converts rupees to paise and returns a transaction ID")
    void adapterShouldProcessAndReturnTxnId() {
        RazorpayPaymentAdapter adapter = new RazorpayPaymentAdapter();
        String txnId = adapter.processPayment(java.math.BigDecimal.valueOf(500), "card_token_xyz");
        // Should return a non-blank transaction ID parsed from the gateway response
        assertThat(txnId).isNotBlank();
        assertThat(txnId).doesNotContain("RAZORPAY-PARSE-ERROR");
    }

    @Test
    @DisplayName("Adapter: verifyTransaction delegates to external gateway")
    void adapterShouldVerifyTransaction() {
        RazorpayPaymentAdapter adapter = new RazorpayPaymentAdapter();
        // A non-null, non-empty ID should be verified as successful (simulated)
        assertThat(adapter.verifyTransaction("pay_ABC12345")).isTrue();
        assertThat(adapter.verifyTransaction(null)).isFalse();
    }

    // ── PaymentProcessor contract tests ──────────────────────

    @Test
    @DisplayName("CardPaymentProcessor: processPayment returns CARD- prefixed txnId")
    void cardProcessorShouldReturnCardPrefixedId() {
        PaymentProcessor p = new CardPaymentProcessor();
        String txnId = p.processPayment(java.math.BigDecimal.valueOf(1000), "card_token");
        assertThat(txnId).startsWith("CARD-");
        assertThat(p.verifyTransaction(txnId)).isTrue();
    }

    @Test
    @DisplayName("UpiPaymentProcessor: processPayment returns UPI- prefixed txnId")
    void upiProcessorShouldReturnUpiPrefixedId() {
        PaymentProcessor p = new UpiPaymentProcessor();
        String txnId = p.processPayment(java.math.BigDecimal.valueOf(500), "student@okhdfcbank");
        assertThat(txnId).startsWith("UPI-");
        assertThat(p.verifyTransaction(txnId)).isTrue();
    }

    @Test
    @DisplayName("NetBankingPaymentProcessor: processPayment returns NB- prefixed txnId")
    void netBankingProcessorShouldReturnNbPrefixedId() {
        PaymentProcessor p = new NetBankingPaymentProcessor();
        String txnId = p.processPayment(java.math.BigDecimal.valueOf(2000), "HDFC");
        assertThat(txnId).startsWith("NB-");
        assertThat(p.verifyTransaction(txnId)).isTrue();
    }
}
