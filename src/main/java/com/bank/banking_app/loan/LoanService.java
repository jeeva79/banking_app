package com.bank.banking_app.loan;

import com.bank.banking_app.account.Account;
import com.bank.banking_app.account.AccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class LoanService {

    @Autowired
    private LoanRepository loanRepository;

    @Autowired
    private AccountRepository accountRepository;

    // =============================================
    // EMI CALCULATION FORMULA
    // EMI = P × r × (1+r)^n / ((1+r)^n - 1)
    // P = principal, r = monthly rate, n = months
    // =============================================
    private BigDecimal calculateEMI(BigDecimal principal,
                                    BigDecimal annualRate,
                                    Integer tenureMonths) {

        // monthly interest rate
        BigDecimal monthlyRate = annualRate
                .divide(new BigDecimal("1200"), 10, RoundingMode.HALF_UP);

        // (1 + r)^n
        BigDecimal onePlusR = BigDecimal.ONE.add(monthlyRate);
        BigDecimal power = onePlusR.pow(tenureMonths, new MathContext(10));

        // EMI = P * r * (1+r)^n / ((1+r)^n - 1)
        BigDecimal numerator = principal
                .multiply(monthlyRate)
                .multiply(power);

        BigDecimal denominator = power.subtract(BigDecimal.ONE);

        return numerator
                .divide(denominator, 2, RoundingMode.HALF_UP);
    }

    // =============================================
    // INTEREST RATE BY LOAN TYPE
    // =============================================
    private BigDecimal getInterestRate(LoanType loanType) {
        switch (loanType) {
            case HOME_LOAN:        return new BigDecimal("8.50");
            case CAR_LOAN:         return new BigDecimal("9.00");
            case EDUCATION_LOAN:   return new BigDecimal("7.50");
            case PERSONAL_LOAN:    return new BigDecimal("12.00");
            case BUSINESS_LOAN:    return new BigDecimal("11.00");
            case GOLD_LOAN:        return new BigDecimal("7.00");
            case AGRICULTURE_LOAN: return new BigDecimal("6.50");
            default:               return new BigDecimal("10.00");
        }
    }

    // =============================================
    // MINIMUM LOAN AMOUNT BY TYPE
    // =============================================
    private BigDecimal getMinimumLoanAmount(LoanType loanType) {
        switch (loanType) {
            case HOME_LOAN:        return new BigDecimal("500000");
            case CAR_LOAN:         return new BigDecimal("100000");
            case EDUCATION_LOAN:   return new BigDecimal("50000");
            case PERSONAL_LOAN:    return new BigDecimal("10000");
            case BUSINESS_LOAN:    return new BigDecimal("200000");
            case GOLD_LOAN:        return new BigDecimal("5000");
            case AGRICULTURE_LOAN: return new BigDecimal("25000");
            default:               return new BigDecimal("10000");
        }
    }

    // =============================================
    // 1. APPLY FOR LOAN
    // =============================================
    @Transactional
    public Loan applyLoan(LoanRequest request) {

        // Check account exists
        Account account = accountRepository
                .findById(request.getAccountId())
                .orElseThrow(() -> new RuntimeException(
                        "Account not found"
                ));

        // Check account is active
        if (!account.getStatus().equals("ACTIVE")) {
            throw new RuntimeException(
                    "Only active accounts can apply for loans"
            );
        }

        LoanType loanType = LoanType.valueOf(request.getLoanType());

        // Check minimum loan amount
        BigDecimal minimumAmount = getMinimumLoanAmount(loanType);
        if (request.getLoanAmount().compareTo(minimumAmount) < 0) {
            throw new RuntimeException(
                    "Minimum loan amount for " + loanType +
                            " is ₹" + minimumAmount
            );
        }

        // Check tenure
        if (request.getTenureMonths() < 3) {
            throw new RuntimeException(
                    "Minimum tenure is 3 months"
            );
        }
        if (request.getTenureMonths() > 360) {
            throw new RuntimeException(
                    "Maximum tenure is 360 months (30 years)"
            );
        }

        // Check if already has active loan of same type
        Long existingLoan = loanRepository.countActiveLoansByType(
                request.getAccountId(), loanType
        );
        if (existingLoan > 0) {
            throw new RuntimeException(
                    "You already have an active " + loanType +
                            ". Cannot apply for same type again"
            );
        }

        // Get interest rate
        BigDecimal interestRate = getInterestRate(loanType);

        // Calculate EMI
        BigDecimal emiAmount = calculateEMI(
                request.getLoanAmount(),
                interestRate,
                request.getTenureMonths()
        );

        // Calculate total repayment
        BigDecimal totalRepayment = emiAmount
                .multiply(new BigDecimal(request.getTenureMonths()))
                .setScale(2, RoundingMode.HALF_UP);

        // Create loan object
        Loan loan = new Loan(
                request.getAccountId(),
                loanType,
                request.getLoanAmount(),
                interestRate,
                request.getTenureMonths(),
                request.getPurpose()
        );

        loan.setEmiAmount(emiAmount);
        loan.setTotalRepaymentAmount(totalRepayment);
        loan.setRemainingAmount(totalRepayment);
        loan.setEmisRemaining(request.getTenureMonths());
        loan.setStatus(LoanStatus.APPLIED);

        return loanRepository.save(loan);
    }

    // =============================================
    // 2. APPROVE LOAN (Admin)
    // =============================================
    @Transactional
    public Loan approveLoan(Long loanId, String remarks) {

        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new RuntimeException(
                        "Loan not found"
                ));

        // Only APPLIED or UNDER_REVIEW can be approved
        if (loan.getStatus() != LoanStatus.APPLIED &&
                loan.getStatus() != LoanStatus.UNDER_REVIEW) {
            throw new RuntimeException(
                    "Loan cannot be approved. Current status: " +
                            loan.getStatus()
            );
        }

        // Credit loan amount to account
        Account account = accountRepository
                .findById(loan.getAccountId())
                .orElseThrow(() -> new RuntimeException(
                        "Account not found"
                ));

        BigDecimal newBalance = account.getBalance()
                .add(loan.getLoanAmount());
        account.setBalance(newBalance);
        accountRepository.save(account);

        // Update loan status
        loan.setStatus(LoanStatus.ACTIVE);
        loan.setApprovedAt(LocalDateTime.now());
        loan.setRemarks(remarks);
        loan.setNextEmiDate(LocalDateTime.now().plusMonths(1));

        return loanRepository.save(loan);
    }

    // =============================================
    // 3. REJECT LOAN (Admin)
    // =============================================
    @Transactional
    public Loan rejectLoan(Long loanId, String remarks) {

        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new RuntimeException(
                        "Loan not found"
                ));

        if (loan.getStatus() != LoanStatus.APPLIED &&
                loan.getStatus() != LoanStatus.UNDER_REVIEW) {
            throw new RuntimeException(
                    "Loan cannot be rejected. Current status: " +
                            loan.getStatus()
            );
        }

        loan.setStatus(LoanStatus.REJECTED);
        loan.setRemarks(remarks);

        return loanRepository.save(loan);
    }

    // =============================================
    // 4. PAY EMI
    // =============================================
    @Transactional
    public Loan payEmi(Long loanId, Long accountId) {

        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new RuntimeException(
                        "Loan not found"
                ));

        // Check loan is active
        if (loan.getStatus() != LoanStatus.ACTIVE) {
            throw new RuntimeException(
                    "Loan is not active. Cannot pay EMI"
            );
        }

        // Check account
        Account account = accountRepository
                .findById(accountId)
                .orElseThrow(() -> new RuntimeException(
                        "Account not found"
                ));

        // Check sufficient balance for EMI
        if (account.getBalance().compareTo(loan.getEmiAmount()) < 0) {
            throw new RuntimeException(
                    "Insufficient balance to pay EMI. " +
                            "Required: ₹" + loan.getEmiAmount() +
                            " Available: ₹" + account.getBalance()
            );
        }

        // Deduct EMI from account
        BigDecimal newBalance = account.getBalance()
                .subtract(loan.getEmiAmount());
        account.setBalance(newBalance);
        accountRepository.save(account);

        // Update loan details
        BigDecimal newAmountPaid = loan.getAmountPaid()
                .add(loan.getEmiAmount());
        BigDecimal newRemainingAmount = loan.getRemainingAmount()
                .subtract(loan.getEmiAmount());

        loan.setAmountPaid(newAmountPaid);
        loan.setRemainingAmount(newRemainingAmount);
        loan.setEmisPaid(loan.getEmisPaid() + 1);
        loan.setEmisRemaining(loan.getEmisRemaining() - 1);
        loan.setNextEmiDate(LocalDateTime.now().plusMonths(1));

        // Check if loan fully paid
        if (loan.getEmisRemaining() == 0) {
            loan.setStatus(LoanStatus.CLOSED);
            loan.setClosedAt(LocalDateTime.now());
            loan.setRemainingAmount(BigDecimal.ZERO);
        }

        return loanRepository.save(loan);
    }

    // =============================================
    // 5. GET LOAN BY ID
    // =============================================
    public Loan getLoanById(Long loanId) {
        return loanRepository.findById(loanId)
                .orElseThrow(() -> new RuntimeException(
                        "Loan not found with id: " + loanId
                ));
    }

    // =============================================
    // 6. GET ALL LOANS FOR ACCOUNT
    // =============================================
    public List<Loan> getLoansByAccount(Long accountId) {

        accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException(
                        "Account not found"
                ));

        return loanRepository.findByAccountId(accountId);
    }

    // =============================================
    // 7. GET ACTIVE LOANS FOR ACCOUNT
    // =============================================
    public List<Loan> getActiveLoans(Long accountId) {
        return loanRepository.findActiveLoans(accountId);
    }

    // =============================================
    // 8. GET ALL LOANS (Admin)
    // =============================================
    public List<Loan> getAllLoans() {
        return loanRepository.findAll();
    }

    // =============================================
    // 9. GET LOANS BY STATUS (Admin)
    // =============================================
    public List<Loan> getLoansByStatus(String status) {
        return loanRepository.findByStatus(
                LoanStatus.valueOf(status)
        );
    }

    // =============================================
    // 10. CALCULATE EMI (Preview before applying)
    // =============================================
    public BigDecimal calculateEmiPreview(BigDecimal loanAmount,
                                          String loanType,
                                          Integer tenureMonths) {

        LoanType type = LoanType.valueOf(loanType);
        BigDecimal interestRate = getInterestRate(type);
        return calculateEMI(loanAmount, interestRate, tenureMonths);
    }

    // =============================================
    // 11. GET LOAN SUMMARY
    // =============================================
    public String getLoanSummary(Long loanId) {

        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new RuntimeException(
                        "Loan not found"
                ));

        return "Loan ID: " + loan.getLoanId() +
                " | Type: " + loan.getLoanType() +
                " | Amount: ₹" + loan.getLoanAmount() +
                " | EMI: ₹" + loan.getEmiAmount() +
                " | EMIs Paid: " + loan.getEmisPaid() +
                " | EMIs Remaining: " + loan.getEmisRemaining() +
                " | Amount Paid: ₹" + loan.getAmountPaid() +
                " | Remaining: ₹" + loan.getRemainingAmount() +
                " | Status: " + loan.getStatus();
    }
}
