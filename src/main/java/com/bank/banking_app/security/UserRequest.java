package com.bank.banking_app.security;

public class UserRequest {

    private String username;
    private String password;
    private String role;
    private Long accountId;

    // ===== Constructors =====
    public UserRequest() {}

    // ===== Getters =====
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getRole() { return role; }
    public Long getAccountId() { return accountId; }

    // ===== Setters =====
    public void setUsername(String username) { this.username = username; }
    public void setPassword(String password) { this.password = password; }
    public void setRole(String role) { this.role = role; }
    public void setAccountId(Long accountId) { this.accountId = accountId; }
}
