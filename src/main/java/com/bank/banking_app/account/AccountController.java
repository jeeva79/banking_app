package com.bank.banking_app.account;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    @Autowired
    private AccountService accountService;

    // =============================================
    // 1. CREATE ACCOUNT
    // POST /api/accounts
    // =============================================
    @PostMapping
    public ResponseEntity<Account> createAccount(
            @RequestBody AccountRequest request) {

        Account account = accountService.createAccount(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(account);
    }

    // =============================================
    // 2. GET ACCOUNT BY ID
    // GET /api/accounts/{accountId}
    // =============================================
    @GetMapping("/{accountId}")
    public ResponseEntity<Account> getAccountById(
            @PathVariable Long accountId) {

        Account account = accountService.getAccountById(accountId);
        return ResponseEntity.ok(account);
    }

    // =============================================
    // 3. GET ALL ACCOUNTS
    // GET /api/accounts
    // =============================================
    @GetMapping
    public ResponseEntity<List<Account>> getAllAccounts() {

        List<Account> accounts = accountService.getAllAccounts();
        return ResponseEntity.ok(accounts);
    }

    // =============================================
    // 4. GET BALANCE
    // GET /api/accounts/{accountId}/balance
    // =============================================
    @GetMapping("/{accountId}/balance")
    public ResponseEntity<String> getBalance(
            @PathVariable Long accountId) {

        // ✅ null check
        if (accountId == null) {
            return ResponseEntity
                    .badRequest()
                    .body("Account ID is required");
        }

        BigDecimal balance = accountService.getBalance(accountId);
        return ResponseEntity.ok("Current Balance: ₹" + balance);
    }
    // =============================================
    // 5. UPDATE ACCOUNT
    // PUT /api/accounts/{accountId}
    // =============================================
    @PutMapping("/{accountId}")
    public ResponseEntity<Account> updateAccount(
            @PathVariable Long accountId,
            @RequestBody AccountRequest request) {

        Account updated = accountService.updateAccount(accountId, request);
        return ResponseEntity.ok(updated);
    }

    // =============================================
    // 6. CLOSE ACCOUNT
    // DELETE /api/accounts/{accountId}
    // =============================================
    @DeleteMapping("/{accountId}")
    public ResponseEntity<String> closeAccount(
            @PathVariable Long accountId) {

        String message = accountService.closeAccount(accountId);
        return ResponseEntity.ok(message);
    }

    // =============================================
    // 7. FREEZE ACCOUNT
    // PUT /api/accounts/{accountId}/freeze
    // =============================================
    @PutMapping("/{accountId}/freeze")
    public ResponseEntity<String> freezeAccount(
            @PathVariable Long accountId) {

        String message = accountService.freezeAccount(accountId);
        return ResponseEntity.ok(message);
    }

    // =============================================
    // 8. ACTIVATE ACCOUNT
    // PUT /api/accounts/{accountId}/activate
    // =============================================
    @PutMapping("/{accountId}/activate")
    public ResponseEntity<String> activateAccount(
            @PathVariable Long accountId) {

        String message = accountService.activateAccount(accountId);
        return ResponseEntity.ok(message);
    }

    // =============================================
    // 9. SEARCH BY NAME
    // GET /api/accounts/search?name=john
    // =============================================
    @GetMapping("/search")
    public ResponseEntity<List<Account>> searchByName(
            @RequestParam String name) {

        List<Account> accounts = accountService.searchByName(name);
        return ResponseEntity.ok(accounts);
    }

    // =============================================
    // 10. GET BY ACCOUNT TYPE
    // GET /api/accounts/type?accountType=SAVINGS
    // =============================================
    @GetMapping("/type")
    public ResponseEntity<List<Account>> getByType(
            @RequestParam String accountType) {

        List<Account> accounts =
                accountService.getAccountsByType(accountType);
        return ResponseEntity.ok(accounts);
    }

    // =============================================
    // 11. GET BY EMAIL
    // GET /api/accounts/email?email=john@gmail.com
    // =============================================
    @GetMapping("/email")
    public ResponseEntity<Account> getByEmail(
            @RequestParam String email) {

        Account account = accountService.getAccountByEmail(email);
        return ResponseEntity.ok(account);
    }
}
