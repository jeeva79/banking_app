package com.bank.banking_app.account;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AccountRepository
        extends JpaRepository<Account, Long> {

    // Find by email
    Optional<Account> findByEmail(String email);

    // Find by phone
    Optional<Account> findByPhone(String phone);

    // Find by PAN number
    Optional<Account> findByPanNumber(String panNumber);

    // Find all active accounts
    List<Account> findByStatus(AccountStatus status);

    // Find by account type
    List<Account> findByAccountType(AccountType accountType);

    // Check if email already exists
    boolean existsByEmail(String email);

    // Check if phone already exists
    boolean existsByPhone(String phone);

    // Check if PAN already exists
    boolean existsByPanNumber(String panNumber);

    // Search by name containing
    @Query("SELECT a FROM Account a WHERE " +
            "LOWER(a.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Account> searchByName(@Param("name") String name);

    // Get balance by account id
    @Query("SELECT a.balance FROM Account a WHERE a.accountId = :accountId")
    Optional<Object> findBalanceByAccountId(@Param("accountId") Long accountId);
}
