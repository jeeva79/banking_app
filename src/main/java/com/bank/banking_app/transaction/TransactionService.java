package com.bank.banking_app.transaction;

import com.bank.banking_app.account.Account;
import com.bank.banking_app.account.AccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class TransactionService {

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private AccountRepository accountRepository;


    // 1. DEPOSIT

    @Transactional
    public Transaction deposit(Long accountId, BigDecimal amount, String description) {

        // Step 1 - find account
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        // Step 2 - check account is active
        if (!account.getStatus().equals("ACTIVE")) {
            throw new RuntimeException("Account is not active");
        }

        // Step 3 - check amount is valid
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Deposit amount must be greater than zero");
        }

        // Step 4 - add money to balance
        BigDecimal newBalance = account.getBalance().add(amount);
        account.setBalance(newBalance);
        accountRepository.save(account);

        // Step 5 - save transaction record
        Transaction transaction = new Transaction(
                null,                          // fromAccount null (deposit has no sender)
                accountId,                     // toAccount
                amount,
                TransactionType.DEPOSIT,
                TransactionStatus.SUCCESS,
                description != null ? description : "Deposit",
                newBalance                     // balance after deposit
        );

        return transactionRepository.save(transaction);
    }


    // 2. WITHDRAWAL

    @Transactional
    public Transaction withdraw(Long accountId, BigDecimal amount, String description) {

        // Step 1 - find account
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        // Step 2 - check account is active
        if (!account.getStatus().equals("ACTIVE")) {
            throw new RuntimeException("Account is not active");
        }

        // Step 3 - check amount is valid
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Withdrawal amount must be greater than zero");
        }

        // Step 4 - check sufficient balance
        if (account.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Insufficient balance. " +
                    "Available: " + account.getBalance());
        }

        // Step 5 - minimum balance check (banks keep min ₹1000)
        BigDecimal minimumBalance = new BigDecimal("1000.00");
        BigDecimal balanceAfter = account.getBalance().subtract(amount);
        if (balanceAfter.compareTo(minimumBalance) < 0) {
            throw new RuntimeException("Cannot withdraw. Minimum balance of ₹1000 must be maintained");
        }

        // Step 6 - deduct amount
        account.setBalance(balanceAfter);
        accountRepository.save(account);

        // Step 7 - save transaction record
        Transaction transaction = new Transaction(
                accountId,                      // fromAccount (who withdrew)
                null,                           // toAccount null (withdrawal has no receiver)
                amount,
                TransactionType.WITHDRAWAL,
                TransactionStatus.SUCCESS,
                description != null ? description : "Withdrawal",
                balanceAfter
        );

        return transactionRepository.save(transaction);
    }

    // 3. FUND TRANSFER

    @Transactional
    public Transaction transfer(Long fromAccountId, Long toAccountId,
                                BigDecimal amount, String description) {

        // Step 1 - cannot transfer to same account
        if (fromAccountId.equals(toAccountId)) {
            throw new RuntimeException("Cannot transfer to the same account");
        }

        // Step 2 - find both accounts
        Account sender = accountRepository.findById(fromAccountId)
                .orElseThrow(() -> new RuntimeException("Sender account not found"));

        Account receiver = accountRepository.findById(toAccountId)
                .orElseThrow(() -> new RuntimeException("Receiver account not found"));

        // Step 3 - check both accounts are active
        if (!sender.getStatus().equals("ACTIVE")) {
            throw new RuntimeException("Sender account is not active");
        }
        if (!receiver.getStatus().equals("ACTIVE")) {
            throw new RuntimeException("Receiver account is not active");
        }

        // Step 4 - check amount is valid
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Transfer amount must be greater than zero");
        }

        // Step 5 - check sufficient balance
        if (sender.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Insufficient balance. " +
                    "Available: " + sender.getBalance());
        }

        // Step 6 - minimum balance check for sender
        BigDecimal minimumBalance = new BigDecimal("1000.00");
        BigDecimal senderBalanceAfter = sender.getBalance().subtract(amount);
        if (senderBalanceAfter.compareTo(minimumBalance) < 0) {
            throw new RuntimeException("Cannot transfer. Minimum balance of ₹1000 must be maintained");
        }

        // Step 7 - deduct from sender
        sender.setBalance(senderBalanceAfter);
        accountRepository.save(sender);

        // Step 8 - add to receiver
        BigDecimal receiverBalanceAfter = receiver.getBalance().add(amount);
        receiver.setBalance(receiverBalanceAfter);
        accountRepository.save(receiver);

        // Step 9 - save transaction record
        Transaction transaction = new Transaction(
                fromAccountId,
                toAccountId,
                amount,
                TransactionType.TRANSFER,
                TransactionStatus.SUCCESS,
                description != null ? description : "Fund Transfer",
                senderBalanceAfter              // sender balance after transfer
        );

        return transactionRepository.save(transaction);
    }


    // 4. GET ALL TRANSACTIONS (History)

    public List<Transaction> getTransactionHistory(Long accountId) {

        // check account exists
        accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        return transactionRepository.findAllByAccountId(accountId);
    }


    // 5. GET SINGLE TRANSACTION

    public Transaction getTransactionById(Long transactionId) {
        return transactionRepository.findById(transactionId)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));
    }


    // 6. MINI STATEMENT (Last 5)

    public List<Transaction> getMiniStatement(Long accountId) {

        accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        return transactionRepository.findTop5ByAccountId(accountId);
    }


    // 7. FULL STATEMENT (Date Range)

    public List<Transaction> getStatement(Long accountId,
                                          LocalDateTime startDate,
                                          LocalDateTime endDate) {

        accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        return transactionRepository.findByAccountIdAndDateRange(
                accountId, startDate, endDate
        );
    }
}