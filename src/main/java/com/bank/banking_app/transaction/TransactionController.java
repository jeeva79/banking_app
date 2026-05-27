package com.bank.banking_app.transaction;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    @Autowired
    private TransactionService transactionService;

    // =============================================
    // 1. DEPOSIT
    // POST /api/transactions/deposit/{accountId}
    // =============================================
    @PostMapping("/deposit/{accountId}")
    public ResponseEntity<Transaction> deposit(
            @PathVariable Long accountId,
            @RequestBody TransactionRequest request) {

        Transaction transaction = transactionService.deposit(
                accountId,
                request.getAmount(),
                request.getDescription()
        );
        return ResponseEntity.ok(transaction);
    }

    // =============================================
    // 2. WITHDRAWAL
    // POST /api/transactions/withdraw/{accountId}
    // =============================================
    @PostMapping("/withdraw/{accountId}")
    public ResponseEntity<Transaction> withdraw(
            @PathVariable Long accountId,
            @RequestBody TransactionRequest request) {

        Transaction transaction = transactionService.withdraw(
                accountId,
                request.getAmount(),
                request.getDescription()
        );
        return ResponseEntity.ok(transaction);
    }

    // =============================================
    // 3. FUND TRANSFER
    // POST /api/transactions/transfer
    // =============================================
    @PostMapping("/transfer")
    public ResponseEntity<Transaction> transfer(
            @RequestBody TransactionRequest request) {

        Transaction transaction = transactionService.transfer(
                request.getFromAccountId(),
                request.getToAccountId(),
                request.getAmount(),
                request.getDescription()
        );
        return ResponseEntity.ok(transaction);
    }

    // =============================================
    // 4. TRANSACTION HISTORY
    // GET /api/transactions/history/{accountId}
    // =============================================
    @GetMapping("/history/{accountId}")
    public ResponseEntity<?> getHistory(
            @PathVariable Long accountId) {

        if (accountId == null) {
            return ResponseEntity
                    .badRequest()
                    .body("Account ID is required");
        }

        List<Transaction> history =
                transactionService.getTransactionHistory(accountId);
        return ResponseEntity.ok(history);
    }
    // =============================================
    // 5. SINGLE TRANSACTION
    // GET /api/transactions/{transactionId}
    // =============================================
    @GetMapping("/{transactionId}")
    public ResponseEntity<Transaction> getById(
            @PathVariable Long transactionId) {

        Transaction transaction =
                transactionService.getTransactionById(transactionId);
        return ResponseEntity.ok(transaction);
    }

    // =============================================
    // 6. MINI STATEMENT (Last 5)
    // GET /api/transactions/mini-statement/{accountId}
    // =============================================
    @GetMapping("/mini-statement/{accountId}")
    public ResponseEntity<?> getMiniStatement(
            @PathVariable Long accountId) {

        if (accountId == null) {
            return ResponseEntity
                    .badRequest()
                    .body("Account ID is required");
        }

        List<Transaction> mini =
                transactionService.getMiniStatement(accountId);
        return ResponseEntity.ok(mini);
    }

    // =============================================
    // 7. FULL STATEMENT (Date Range)
    // GET /api/transactions/statement/{accountId}
    //     ?startDate=2024-01-01T00:00:00
    //     &endDate=2024-12-31T23:59:59
    // =============================================
    @GetMapping("/statement/{accountId}")
    public ResponseEntity<List<Transaction>> getStatement(
            @PathVariable Long accountId,
            @RequestParam LocalDateTime startDate,
            @RequestParam LocalDateTime endDate) {

        List<Transaction> statement =
                transactionService.getStatement(accountId, startDate, endDate);
        return ResponseEntity.ok(statement);
    }
}