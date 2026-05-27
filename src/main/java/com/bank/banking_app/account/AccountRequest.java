package com.bank.banking_app.account;


import java.math.BigDecimal;

public class AccountRequest {

    private String name;
    private String email;
    private String phone;
    private BigDecimal initialDeposit;
    private String accountType;
    private String address;
    private String panNumber;
    private String aadharNumber;

    // ===== Constructors =====
    public AccountRequest() {}

    // ===== Getters =====
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public BigDecimal getInitialDeposit() { return initialDeposit; }
    public String getAccountType() { return accountType; }
    public String getAddress() { return address; }
    public String getPanNumber() { return panNumber; }
    public String getAadharNumber() { return aadharNumber; }

    // ===== Setters =====
    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setInitialDeposit(BigDecimal initialDeposit) { this.initialDeposit = initialDeposit; }
    public void setAccountType(String accountType) { this.accountType = accountType; }
    public void setAddress(String address) { this.address = address; }
    public void setPanNumber(String panNumber) { this.panNumber = panNumber; }
    public void setAadharNumber(String aadharNumber) { this.aadharNumber = aadharNumber; }
}
