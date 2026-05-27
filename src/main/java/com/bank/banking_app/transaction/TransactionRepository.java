package com.bank.banking_app.transaction;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TransactionRepository
        extends JpaRepository<Transaction, Long> {

    // All transactions where account is sender or receiver
    @Query("SELECT t FROM Transaction t WHERE " +
            "t.fromAccount = :accountId OR t.toAccount = :accountId " +
            "ORDER BY t.date DESC")
    List<Transaction> findAllByAccountId(@Param("accountId") Long accountId);

    // Last 5 transactions — mini statement
    @Query("SELECT t FROM Transaction t WHERE " +
            "t.fromAccount = :accountId OR t.toAccount = :accountId " +
            "ORDER BY t.date DESC LIMIT 5")
    List<Transaction> findTop5ByAccountId(@Param("accountId") Long accountId);

    // Filter by date range — full statement
    @Query("SELECT t FROM Transaction t WHERE " +
            "(t.fromAccount = :accountId OR t.toAccount = :accountId) " +
            "AND t.date BETWEEN :startDate AND :endDate " +
            "ORDER BY t.date DESC")
    List<Transaction> findByAccountIdAndDateRange(
            @Param("accountId") Long accountId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );

    // Only deposits for an account
    @Query("SELECT t FROM Transaction t WHERE " +
            "t.toAccount = :accountId AND t.type = 'DEPOSIT' " +
            "ORDER BY t.date DESC")
    List<Transaction> findDepositsByAccountId(@Param("accountId") Long accountId);

    // Only withdrawals for an account
    @Query("SELECT t FROM Transaction t WHERE " +
            "t.fromAccount = :accountId AND t.type = 'WITHDRAWAL' " +
            "ORDER BY t.date DESC")
    List<Transaction> findWithdrawalsByAccountId(@Param("accountId") Long accountId);
}