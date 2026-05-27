package com.bank.banking_app.loan;


import java.math.BigDecimal;

public class LoanRequest {

    private Long accountId;
    private String loanType;
    private BigDecimal loanAmount;
    private Integer tenureMonths;
    private String purpose;

    // for EMI payment
    private BigDecimal emiPaymentAmount;

    // for approve/reject
    private String remarks;

    // ===== Constructors =====
    public LoanRequest() {}

    // ===== Getters =====
    public Long getAccountId() { return accountId; }
    public String getLoanType() { return loanType; }
    public BigDecimal getLoanAmount() { return loanAmount; }
    public Integer getTenureMonths() { return tenureMonths; }
    public String getPurpose() { return purpose; }
    public BigDecimal getEmiPaymentAmount() { return emiPaymentAmount; }
    public String getRemarks() { return remarks; }

    // ===== Setters =====
    public void setAccountId(Long accountId) { this.accountId = accountId; }
    public void setLoanType(String loanType) { this.loanType = loanType; }
    public void setLoanAmount(BigDecimal loanAmount) { this.loanAmount = loanAmount; }
    public void setTenureMonths(Integer tenureMonths) { this.tenureMonths = tenureMonths; }
    public void setPurpose(String purpose) { this.purpose = purpose; }
    public void setEmiPaymentAmount(BigDecimal emiPaymentAmount) { this.emiPaymentAmount = emiPaymentAmount; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
}
