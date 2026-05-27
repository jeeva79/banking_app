package com.bank.banking_app.security;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository
        extends JpaRepository<User, Long> {

    // Find user by username for login
    Optional<User> findByUsername(String username);

    // Check username already exists
    boolean existsByUsername(String username);

    // Find by account id
    Optional<User> findByAccountId(Long accountId);

    // Find all by role
    java.util.List<User> findByRole(UserRole role);
}