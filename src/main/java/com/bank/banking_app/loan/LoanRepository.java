package com.bank.banking_app.loan;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LoanRepository
        extends JpaRepository<Loan, Long> {

    // All loans for an account
    List<Loan> findByAccountId(Long accountId);

    // Loans by status
    List<Loan> findByStatus(LoanStatus status);

    // Loans by type
    List<Loan> findByLoanType(LoanType loanType);

    // Loans by account and status
    List<Loan> findByAccountIdAndStatus(Long accountId, LoanStatus status);

    // Active loans for account
    @Query("SELECT l FROM Loan l WHERE " +
            "l.accountId = :accountId " +
            "AND l.status = 'ACTIVE'")
    List<Loan> findActiveLoans(@Param("accountId") Long accountId);

    // Check if account already has active loan of same type
    @Query("SELECT COUNT(l) FROM Loan l WHERE " +
            "l.accountId = :accountId " +
            "AND l.loanType = :loanType " +
            "AND (l.status = 'ACTIVE' OR l.status = 'APPROVED' " +
            "OR l.status = 'APPLIED' OR l.status = 'UNDER_REVIEW')")
    Long countActiveLoansByType(
            @Param("accountId") Long accountId,
            @Param("loanType") LoanType loanType
    );

    // Total outstanding loan amount for account
    @Query("SELECT SUM(l.remainingAmount) FROM Loan l WHERE " +
            "l.accountId = :accountId AND l.status = 'ACTIVE'")
    Object getTotalOutstandingAmount(@Param("accountId") Long accountId);
}
