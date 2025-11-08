package com.example.instructions.model;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;

public class CanonicalTrade {

    @NotBlank
    private String accountNumber;

    @NotBlank
    @Pattern(regexp = "^[A-Za-z0-9_-]{3,32}$", message = "security_id invalid format")
    private String securityId;

    @NotBlank
    private String tradeType; // "Buy"/"B", "Sell"/"S" — normalized later

    @NotNull
    @DecimalMin(value = "0.0", inclusive = false)
    private BigDecimal amount;

    @NotNull
    private Instant timestamp;

    public CanonicalTrade() {}

    public CanonicalTrade(String accountNumber, String securityId, String tradeType,
                          BigDecimal amount, Instant timestamp) {
        this.accountNumber = accountNumber;
        this.securityId = securityId;
        this.tradeType = tradeType;
        this.amount = amount;
        this.timestamp = timestamp;
    }

    public String key() {
        return (accountNumber == null ? "NA" : accountNumber) + "|" + securityId + "|" + tradeType + "|" + amount + "|" + timestamp;
    }

    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }
    public String getSecurityId() { return securityId; }
    public void setSecurityId(String securityId) { this.securityId = securityId; }
    public String getTradeType() { return tradeType; }
    public void setTradeType(String tradeType) { this.tradeType = tradeType; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }
}

