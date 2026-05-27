package com.bank.banking_app.transaction;


import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long transactionId;

    // for transfer — who sent
    private Long fromAccount;

    // for transfer — who received
    private Long toAccount;

    @Column(nullable = false)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    private TransactionType type;

    @Enumerated(EnumType.STRING)
    private TransactionStatus status;

    private String description;

    private LocalDateTime date;

    // balance after this transaction
    private BigDecimal balanceAfterTransaction;

    @PrePersist
    public void prePersist() {
        this.date = LocalDateTime.now();
        if (this.status == null) {
            this.status = TransactionStatus.SUCCESS;
        }
    }

    // ===== Constructors =====
    public Transaction() {}

    public Transaction(Long fromAccount, Long toAccount,
                       BigDecimal amount, TransactionType type,
                       TransactionStatus status, String description,
                       BigDecimal balanceAfterTransaction) {
        this.fromAccount = fromAccount;
        this.toAccount = toAccount;
        this.amount = amount;
        this.type = type;
        this.status = status;
        this.description = description;
        this.balanceAfterTransaction = balanceAfterTransaction;
    }

    // ===== Getters =====
    public Long getTransactionId() { return transactionId; }
    public Long getFromAccount() { return fromAccount; }
    public Long getToAccount() { return toAccount; }
    public BigDecimal getAmount() { return amount; }
    public TransactionType getType() { return type; }
    public TransactionStatus getStatus() { return status; }
    public String getDescription() { return description; }
    public LocalDateTime getDate() { return date; }
    public BigDecimal getBalanceAfterTransaction() { return balanceAfterTransaction; }

    // ===== Setters =====
    public void setTransactionId(Long transactionId) { this.transactionId = transactionId; }
    public void setFromAccount(Long fromAccount) { this.fromAccount = fromAccount; }
    public void setToAccount(Long toAccount) { this.toAccount = toAccount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public void setType(TransactionType type) { this.type = type; }
    public void setStatus(TransactionStatus status) { this.status = status; }
    public void setDescription(String description) { this.description = description; }
    public void setDate(LocalDateTime date) { this.date = date; }
    public void setBalanceAfterTransaction(BigDecimal balanceAfterTransaction) {
        this.balanceAfterTransaction = balanceAfterTransaction;
    }
}