package com.example.instructions.util;

import com.example.instructions.model.CanonicalTrade;
import com.example.instructions.model.PlatformTrade;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class TradeTransformerTest {

    @Test
    void maskAccount_masksAllButLast4() {
        assertEquals("*****1234", TradeTransformer.maskAccount("001234"));
        assertEquals("*****1234", TradeTransformer.maskAccount("98761234"));
        assertEquals("*****1234", TradeTransformer.maskAccount("98-76-1234"));
    }

    @Test
    void normalizeSecurity_uppercaseAndValidate() {
        assertEquals("ABC123", TradeTransformer.normalizeSecurity("abc123"));
        assertThrows(IllegalArgumentException.class,
                () -> TradeTransformer.normalizeSecurity("a!"));
    }

    @Test
    void normalizeType_mapsBuySellToCodes() {
        assertEquals("B", TradeTransformer.normalizeType("Buy"));
        assertEquals("S", TradeTransformer.normalizeType("SELL"));
        assertThrows(IllegalArgumentException.class,
                () -> TradeTransformer.normalizeType("Hold"));
    }

    @Test
    void toCanonical_createsNormalizedCanonicalTrade() {
        CanonicalTrade c = TradeTransformer.toCanonical(
                "123456789",
                "abc123",
                "buy",
                new BigDecimal("10.5"),
                Instant.parse("2025-08-04T21:15:33Z")
        );

        assertEquals("ABC123", c.getSecurityId());
        assertEquals("B", c.getTradeType());
        assertEquals(new BigDecimal("10.5"), c.getAmount());
        assertEquals(Instant.parse("2025-08-04T21:15:33Z"), c.getTimestamp());
    }

    @Test
    void toPlatform_buildsPlatformTradeWithMaskedAccount() {
        CanonicalTrade c = new CanonicalTrade(
                "9876543210",
                "abc123",
                "Buy",
                new BigDecimal("100000"),
                Instant.parse("2025-08-04T21:15:33Z")
        );

        PlatformTrade p = TradeTransformer.toPlatform("ACCT123", c);

        assertEquals("ACCT123", p.getPlatformId());
        assertNotNull(p.getTrade());
        assertEquals("*****3210", p.getTrade().getAccount());
        assertEquals("ABC123", p.getTrade().getSecurity());
        assertEquals("B", p.getTrade().getType());
        assertEquals(new BigDecimal("100000"), p.getTrade().getAmount());
        assertEquals("2025-08-04T21:15:33Z", p.getTrade().getTimestamp());
    }
}


