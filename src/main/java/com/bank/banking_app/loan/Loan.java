package com.bank.banking_app.loan;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "loans")
public class Loan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long loanId;

    // which account applied for loan
    private Long accountId;

    @Enumerated(EnumType.STRING)
    private LoanType loanType;

    @Column(nullable = false)
    private BigDecimal loanAmount;

    // interest rate per year (e.g. 8.5)
    private BigDecimal interestRate;

    // in months (e.g. 60 months = 5 years)
    private Integer tenureMonths;

    // monthly EMI amount
    private BigDecimal emiAmount;

    // total amount to pay back
    private BigDecimal totalRepaymentAmount;

    // how much paid so far
    private BigDecimal amountPaid;

    // how much remaining
    private BigDecimal remainingAmount;

    // how many EMIs paid
    private Integer emisPaid;

    // how many EMIs remaining
    private Integer emisRemaining;

    @Enumerated(EnumType.STRING)
    private LoanStatus status;

    private String purpose;

    private String remarks;

    private LocalDateTime appliedAt;

    private LocalDateTime approvedAt;

    private LocalDateTime closedAt;

    private LocalDateTime nextEmiDate;

    @PrePersist
    public void prePersist() {
        this.appliedAt = LocalDateTime.now();
        if (this.status == null) {
            this.status = LoanStatus.APPLIED;
        }
        if (this.amountPaid == null) {
            this.amountPaid = BigDecimal.ZERO;
        }
        if (this.emisPaid == null) {
            this.emisPaid = 0;
        }
    }

    // ===== Constructors =====
    public Loan() {}

    public Loan(Long accountId, LoanType loanType,
                BigDecimal loanAmount, BigDecimal interestRate,
                Integer tenureMonths, String purpose) {
        this.accountId = accountId;
        this.loanType = loanType;
        this.loanAmount = loanAmount;
        this.interestRate = interestRate;
        this.tenureMonths = tenureMonths;
        this.purpose = purpose;
    }

    // ===== Getters =====
    public Long getLoanId() { return loanId; }
    public Long getAccountId() { return accountId; }
    public LoanType getLoanType() { return loanType; }
    public BigDecimal getLoanAmount() { return loanAmount; }
    public BigDecimal getInterestRate() { return interestRate; }
    public Integer getTenureMonths() { return tenureMonths; }
    public BigDecimal getEmiAmount() { return emiAmount; }
    public BigDecimal getTotalRepaymentAmount() { return totalRepaymentAmount; }
    public BigDecimal getAmountPaid() { return amountPaid; }
    public BigDecimal getRemainingAmount() { return remainingAmount; }
    public Integer getEmisPaid() { return emisPaid; }
    public Integer getEmisRemaining() { return emisRemaining; }
    public LoanStatus getStatus() { return status; }
    public String getPurpose() { return purpose; }
    public String getRemarks() { return remarks; }
    public LocalDateTime getAppliedAt() { return appliedAt; }
    public LocalDateTime getApprovedAt() { return approvedAt; }
    public LocalDateTime getClosedAt() { return closedAt; }
    public LocalDateTime getNextEmiDate() { return nextEmiDate; }

    // ===== Setters =====
    public void setLoanId(Long loanId) { this.loanId = loanId; }
    public void setAccountId(Long accountId) { this.accountId = accountId; }
    public void setLoanType(LoanType loanType) { this.loanType = loanType; }
    public void setLoanAmount(BigDecimal loanAmount) { this.loanAmount = loanAmount; }
    public void setInterestRate(BigDecimal interestRate) { this.interestRate = interestRate; }
    public void setTenureMonths(Integer tenureMonths) { this.tenureMonths = tenureMonths; }
    public void setEmiAmount(BigDecimal emiAmount) { this.emiAmount = emiAmount; }
    public void setTotalRepaymentAmount(BigDecimal totalRepaymentAmount) { this.totalRepaymentAmount = totalRepaymentAmount; }
    public void setAmountPaid(BigDecimal amountPaid) { this.amountPaid = amountPaid; }
    public void setRemainingAmount(BigDecimal remainingAmount) { this.remainingAmount = remainingAmount; }
    public void setEmisPaid(Integer emisPaid) { this.emisPaid = emisPaid; }
    public void setEmisRemaining(Integer emisRemaining) { this.emisRemaining = emisRemaining; }
    public void setStatus(LoanStatus status) { this.status = status; }
    public void setPurpose(String purpose) { this.purpose = purpose; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
    public void setAppliedAt(LocalDateTime appliedAt) { this.appliedAt = appliedAt; }
    public void setApprovedAt(LocalDateTime approvedAt) { this.approvedAt = approvedAt; }
    public void setClosedAt(LocalDateTime closedAt) { this.closedAt = closedAt; }
    public void setNextEmiDate(LocalDateTime nextEmiDate) { this.nextEmiDate = nextEmiDate; }
}
