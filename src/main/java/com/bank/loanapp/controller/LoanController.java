package com.bank.loanapp.controller;

import com.bank.loanapp.dto.DashboardResponse;
import com.bank.loanapp.dto.LoanApplicationRequest;
import com.bank.loanapp.entity.Loan;
import com.bank.loanapp.entity.LoanScheme;
import com.bank.loanapp.service.LoanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/loans")
@CrossOrigin(origins = "*")
public class LoanController {

    @Autowired
    private LoanService loanService;

    @PostMapping("/apply")
    public ResponseEntity<?> applyForLoan(@RequestBody LoanApplicationRequest request) {
        try {
            return ResponseEntity.ok(loanService.applyForLoan(request));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/dashboard/{userId}")
    public ResponseEntity<?> getDashboard(@PathVariable int userId) {
        try {
            DashboardResponse response = loanService.getUserDashboard(userId);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/schemes")
    public ResponseEntity<List<LoanScheme>> getSchemes() {
        return ResponseEntity.ok(loanService.getAllSchemes());
    }

    @GetMapping("/payments/{loanId}")
    public ResponseEntity<?> getPayments(@PathVariable int loanId) {
        return ResponseEntity.ok(loanService.getPaymentsByLoan(loanId));
    }

    @GetMapping("/timeline/{loanId}")
    public ResponseEntity<?> getTimeline(@PathVariable int loanId) {
        try {
            List<Map<String, Object>> timeline = loanService.getRepaymentTimeline(loanId);
            return ResponseEntity.ok(timeline);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/byloanid/{applicationId}")
    public ResponseEntity<?> getLoanByApplicationId(@PathVariable int applicationId) {
        try {
            Optional<Loan> loan = loanService.getLoanByApplicationId(applicationId);
            if (loan.isPresent())
                return ResponseEntity.ok(loan.get());
            return ResponseEntity.notFound().build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}