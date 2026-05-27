package com.bank.banking_app.transaction;


import java.math.BigDecimal;

public class TransactionRequest {

    private Long fromAccountId;   // used in transfer, withdrawal
    private Long toAccountId;     // used in transfer
    private BigDecimal amount;
    private String description;

    // ===== Constructors =====
    public TransactionRequest() {}

    // ===== Getters =====
    public Long getFromAccountId() { return fromAccountId; }
    public Long getToAccountId() { return toAccountId; }
    public BigDecimal getAmount() { return amount; }
    public String getDescription() { return description; }

    // ===== Setters =====
    public void setFromAccountId(Long fromAccountId) { this.fromAccountId = fromAccountId; }
    public void setToAccountId(Long toAccountId) { this.toAccountId = toAccountId; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public void setDescription(String description) { this.description = description; }
}
