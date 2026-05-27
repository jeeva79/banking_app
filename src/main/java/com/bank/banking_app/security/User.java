package com.bank.banking_app.security;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userId;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    private UserRole role;

    // linked to account
    private Long accountId;

    private boolean isActive;

    private LocalDateTime createdAt;

    private LocalDateTime lastLogin;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
        this.isActive = true;
        if (this.role == null) {
            this.role = UserRole.CUSTOMER;
        }
    }

    // ===== Constructors =====
    public User() {}

    public User(String username, String password,
                UserRole role, Long accountId) {
        this.username = username;
        this.password = password;
        this.role = role;
        this.accountId = accountId;
    }

    // ===== Getters =====
    public Long getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public UserRole getRole() { return role; }
    public Long getAccountId() { return accountId; }
    public boolean isActive() { return isActive; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getLastLogin() { return lastLogin; }

    // ===== Setters =====
    public void setUserId(Long userId) { this.userId = userId; }
    public void setUsername(String username) { this.username = username; }
    public void setPassword(String password) { this.password = password; }
    public void setRole(UserRole role) { this.role = role; }
    public void setAccountId(Long accountId) { this.accountId = accountId; }
    public void setActive(boolean active) { isActive = active; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setLastLogin(LocalDateTime lastLogin) { this.lastLogin = lastLogin; }
}
