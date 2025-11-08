package com.example.instructions.util;

import com.example.instructions.model.CanonicalTrade;
import com.example.instructions.model.PlatformTrade;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Locale;
import java.util.Objects;

public final class TradeTransformer {
    private TradeTransformer() {}

    public static String maskAccount(String raw) {
        if (raw == null) return null;
        String digits = raw.replaceAll("\\D", "");
        if (digits.length() <= 4) return "****" + digits;
        String last4 = digits.substring(digits.length() - 4);
        return "*****" + last4;
    }

    public static String normalizeSecurity(String raw) {
        if (raw == null) throw new IllegalArgumentException("security_id required");
        String up = raw.trim().toUpperCase(Locale.ROOT);
        if (!up.matches("^[A-Z0-9_-]{3,32}$")) {
            throw new IllegalArgumentException("security_id invalid format");
        }
        return up;
    }

    public static String normalizeType(String raw) {
        if (raw == null) throw new IllegalArgumentException("trade_type required");
        String s = raw.trim().toUpperCase(Locale.ROOT);
        if ("B".equals(s) || "BUY".equals(s)) return "B";
        if ("S".equals(s) || "SELL".equals(s)) return "S";
        throw new IllegalArgumentException("Unsupported trade_type: " + raw);
    }

    public static CanonicalTrade toCanonical(String accountNumber, String securityId, String tradeType,
                                             BigDecimal amount, Instant timestamp) {
        return new CanonicalTrade(
                accountNumber,
                normalizeSecurity(securityId),
                normalizeType(tradeType),
                Objects.requireNonNull(amount, "amount required"),
                Objects.requireNonNull(timestamp, "timestamp required")
        );
    }

    public static PlatformTrade toPlatform(String platformId, CanonicalTrade c) {
        PlatformTrade.Trade t = new PlatformTrade.Trade(
                maskAccount(c.getAccountNumber()),
                normalizeSecurity(c.getSecurityId()),
                normalizeType(c.getTradeType()),
                c.getAmount(),
                c.getTimestamp().toString() 
        );
        return new PlatformTrade(platformId, t);
    }
}

