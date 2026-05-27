package com.bank.banking_app.loan;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/loans")
public class LoanController {

    @Autowired
    private LoanService loanService;

    // =============================================
    // 1. APPLY FOR LOAN
    // POST /api/loans/apply
    // =============================================
    @PostMapping("/apply")
    public ResponseEntity<Loan> applyLoan(
            @RequestBody LoanRequest request) {

        Loan loan = loanService.applyLoan(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(loan);
    }

    // =============================================
    // 2. APPROVE LOAN
    // PUT /api/loans/{loanId}/approve
    // =============================================
    @PutMapping("/{loanId}/approve")
    public ResponseEntity<Loan> approveLoan(
            @PathVariable Long loanId,
            @RequestBody LoanRequest request) {

        Loan loan = loanService.approveLoan(
                loanId, request.getRemarks()
        );
        return ResponseEntity.ok(loan);
    }

    // =============================================
    // 3. REJECT LOAN
    // PUT /api/loans/{loanId}/reject
    // =============================================
    @PutMapping("/{loanId}/reject")
    public ResponseEntity<Loan> rejectLoan(
            @PathVariable Long loanId,
            @RequestBody LoanRequest request) {

        Loan loan = loanService.rejectLoan(
                loanId, request.getRemarks()
        );
        return ResponseEntity.ok(loan);
    }

    // =============================================
    // 4. PAY EMI
    // PUT /api/loans/{loanId}/pay-emi/{accountId}
    // =============================================
    @PutMapping("/{loanId}/pay-emi/{accountId}")
    public ResponseEntity<Loan> payEmi(
            @PathVariable Long loanId,
            @PathVariable Long accountId) {

        Loan loan = loanService.payEmi(loanId, accountId);
        return ResponseEntity.ok(loan);
    }

    // =============================================
    // 5. GET LOAN BY ID
    // GET /api/loans/{loanId}
    // =============================================
    @GetMapping("/{loanId}")
    public ResponseEntity<Loan> getLoanById(
            @PathVariable Long loanId) {

        Loan loan = loanService.getLoanById(loanId);
        return ResponseEntity.ok(loan);
    }

    // =============================================
    // 6. GET ALL LOANS FOR ACCOUNT
    // GET /api/loans/account/{accountId}
    // =============================================
    @GetMapping("/account/{accountId}")
    public ResponseEntity<List<Loan>> getLoansByAccount(
            @PathVariable Long accountId) {

        List<Loan> loans = loanService.getLoansByAccount(accountId);
        return ResponseEntity.ok(loans);
    }

    // =============================================
    // 7. GET ACTIVE LOANS FOR ACCOUNT
    // GET /api/loans/account/{accountId}/active
    // =============================================
    @GetMapping("/account/{accountId}/active")
    public ResponseEntity<?> getActiveLoans(
            @PathVariable Long accountId) {

        if (accountId == null) {
            return ResponseEntity
                    .badRequest()
                    .body("Account ID is required");
        }

        List<Loan> loans = loanService.getActiveLoans(accountId);
        return ResponseEntity.ok(loans);
    }

    // =============================================
    // 8. GET ALL LOANS (Admin)
    // GET /api/loans
    // =============================================
    @GetMapping
    public ResponseEntity<List<Loan>> getAllLoans() {

        List<Loan> loans = loanService.getAllLoans();
        return ResponseEntity.ok(loans);
    }

    // =============================================
    // 9. GET LOANS BY STATUS
    // GET /api/loans/status?status=APPLIED
    // =============================================
    @GetMapping("/status")
    public ResponseEntity<List<Loan>> getLoansByStatus(
            @RequestParam String status) {

        List<Loan> loans = loanService.getLoansByStatus(status);
        return ResponseEntity.ok(loans);
    }

    // =============================================
    // 10. CALCULATE EMI PREVIEW
    // GET /api/loans/calculate-emi
    //     ?loanAmount=500000
    //     &loanType=HOME_LOAN
    //     &tenureMonths=120
    // =============================================
    @GetMapping("/calculate-emi")
    public ResponseEntity<String> calculateEmi(
            @RequestParam BigDecimal loanAmount,
            @RequestParam String loanType,
            @RequestParam Integer tenureMonths) {

        BigDecimal emi = loanService.calculateEmiPreview(
                loanAmount, loanType, tenureMonths
        );
        return ResponseEntity.ok(
                "Monthly EMI for ₹" + loanAmount +
                        " " + loanType +
                        " for " + tenureMonths + " months = ₹" + emi
        );
    }

    // =============================================
    // 11. GET LOAN SUMMARY
    // GET /api/loans/{loanId}/summary
    // =============================================
    @GetMapping("/{loanId}/summary")
    public ResponseEntity<String> getLoanSummary(
            @PathVariable Long loanId) {

        String summary = loanService.getLoanSummary(loanId);
        return ResponseEntity.ok(summary);
    }
}
