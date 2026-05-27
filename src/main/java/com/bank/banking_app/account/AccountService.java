package com.bank.banking_app.account;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class AccountService {

    @Autowired
    private AccountRepository accountRepository;

    // =============================================
    // 1. CREATE ACCOUNT
    // =============================================
    @Transactional
    public Account createAccount(AccountRequest request) {

        // Check name not empty
        if (request.getName() == null || request.getName().isEmpty()) {
            throw new RuntimeException("Name is required");
        }

        // Check email not duplicate
        if (accountRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already registered");
        }

        // Check phone not duplicate
        if (accountRepository.existsByPhone(request.getPhone())) {
            throw new RuntimeException("Phone number already registered");
        }

        // Check PAN not duplicate
        if (accountRepository.existsByPanNumber(request.getPanNumber())) {
            throw new RuntimeException("PAN number already registered");
        }

        // Minimum initial deposit check
        BigDecimal minimumDeposit = new BigDecimal("1000.00");
        if (request.getInitialDeposit().compareTo(minimumDeposit) < 0) {
            throw new RuntimeException(
                    "Minimum initial deposit is ₹1000"
            );
        }

        // Create account object
        Account account = new Account(
                request.getName(),
                request.getEmail(),
                request.getPhone(),
                request.getInitialDeposit(),
                AccountType.valueOf(request.getAccountType()),
                AccountStatus.ACTIVE,
                request.getAddress(),
                request.getPanNumber(),
                request.getAadharNumber()
        );

        return accountRepository.save(account);
    }

    // =============================================
    // 2. GET ACCOUNT BY ID
    // =============================================
    public Account getAccountById(Long accountId) {
        return accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException(
                        "Account not found with id: " + accountId
                ));
    }

    // =============================================
    // 3. GET ALL ACCOUNTS
    // =============================================
    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
    }

    // =============================================
    // 4. GET BALANCE
    // =============================================
    public BigDecimal getBalance(Long accountId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException(
                        "Account not found with id: " + accountId
                ));
        return account.getBalance();
    }

    // =============================================
    // 5. UPDATE ACCOUNT DETAILS
    // =============================================
    @Transactional
    public Account updateAccount(Long accountId, AccountRequest request) {

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException(
                        "Account not found with id: " + accountId
                ));

        // Only update fields that are provided
        if (request.getName() != null) {
            account.setName(request.getName());
        }
        if (request.getPhone() != null) {
            // Check phone not taken by another account
            if (accountRepository.existsByPhone(request.getPhone())) {
                throw new RuntimeException("Phone number already registered");
            }
            account.setPhone(request.getPhone());
        }
        if (request.getAddress() != null) {
            account.setAddress(request.getAddress());
        }

        return accountRepository.save(account);
    }

    // =============================================
    // 6. CLOSE ACCOUNT
    // =============================================
    @Transactional
    public String closeAccount(Long accountId) {

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException(
                        "Account not found with id: " + accountId
                ));

        // Cannot close if balance remaining
        if (account.getBalance().compareTo(BigDecimal.ZERO) > 0) {
            throw new RuntimeException(
                    "Cannot close account. Please withdraw remaining " +
                            "balance of ₹" + account.getBalance() + " first"
            );
        }

        // Cannot close already closed account
        if (account.getStatus() == AccountStatus.CLOSED) {
            throw new RuntimeException("Account is already closed");
        }

        account.setStatus(AccountStatus.CLOSED);
        accountRepository.save(account);

        return "Account closed successfully";
    }

    // =============================================
    // 7. FREEZE ACCOUNT
    // =============================================
    @Transactional
    public String freezeAccount(Long accountId) {

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException(
                        "Account not found with id: " + accountId
                ));

        if (account.getStatus() == AccountStatus.FROZEN) {
            throw new RuntimeException("Account is already frozen");
        }

        account.setStatus(AccountStatus.FROZEN);
        accountRepository.save(account);

        return "Account frozen successfully";
    }

    // =============================================
    // 8. ACTIVATE ACCOUNT
    // =============================================
    @Transactional
    public String activateAccount(Long accountId) {

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException(
                        "Account not found with id: " + accountId
                ));

        if (account.getStatus() == AccountStatus.ACTIVE) {
            throw new RuntimeException("Account is already active");
        }

        if (account.getStatus() == AccountStatus.CLOSED) {
            throw new RuntimeException("Cannot activate a closed account");
        }

        account.setStatus(AccountStatus.ACTIVE);
        accountRepository.save(account);

        return "Account activated successfully";
    }

    // =============================================
    // 9. SEARCH ACCOUNT BY NAME
    // =============================================
    public List<Account> searchByName(String name) {
        return accountRepository.searchByName(name);
    }

    // =============================================
    // 10. GET ACCOUNTS BY TYPE
    // =============================================
    public List<Account> getAccountsByType(String accountType) {
        return accountRepository.findByAccountType(
                AccountType.valueOf(accountType)
        );
    }

    // =============================================
    // 11. GET ACCOUNT BY EMAIL
    // =============================================
    public Account getAccountByEmail(String email) {
        return accountRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException(
                        "Account not found with email: " + email
                ));
    }
}
