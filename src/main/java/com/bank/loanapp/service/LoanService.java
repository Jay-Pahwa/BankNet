package com.bank.loanapp.service;

import com.bank.loanapp.dto.DashboardResponse;
import com.bank.loanapp.dto.LoanApplicationRequest;
import com.bank.loanapp.entity.*;
import com.bank.loanapp.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class LoanService {

    @Autowired
    private LoanApplicationRepository loanApplicationRepository;

    @Autowired
    private LoanRepository loanRepository;

    @Autowired
    private UserTrustScoreRepository trustScoreRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private LoanSchemeRepository loanSchemeRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    // Apply for loan - checks trust score first
    public LoanApplication applyForLoan(LoanApplicationRequest request) {
        // Check trust score
        Optional<UserTrustScore> trustOpt = trustScoreRepository.findByUserId(request.getUserId());
        if (trustOpt.isPresent()) {
            int score = trustOpt.get().getScore();
            if (score < 40) {
                throw new RuntimeException("Loan blocked. Your trust score is too low: " + score);
            }
            // Check max amount based on trust score
            if (score < 60 && request.getLoanAmount().doubleValue() > 50000) {
                throw new RuntimeException("Your trust score only allows loans up to ₹50,000");
            } else if (score < 80 && request.getLoanAmount().doubleValue() > 500000) {
                throw new RuntimeException("Your trust score only allows loans up to ₹5,00,000");
            }
        }

        // Check scheme max amount
        Optional<LoanScheme> schemeOpt = loanSchemeRepository.findById(request.getSchemeId());
        if (schemeOpt.isPresent()) {
            LoanScheme scheme = schemeOpt.get();
            if (request.getLoanAmount().compareTo(scheme.getMaxAmount()) > 0) {
                throw new RuntimeException("Amount exceeds scheme maximum of ₹" + scheme.getMaxAmount());
            }
        }

        LoanApplication application = new LoanApplication();
        application.setUserId(request.getUserId());
        application.setLoanAmount(request.getLoanAmount());
        application.setApplicationDate(LocalDate.now());
        application.setStatus("pending");
        application.setSchemeId(request.getSchemeId());

        return loanApplicationRepository.save(application);
    }

    // Get user dashboard data
    public DashboardResponse getUserDashboard(int userId) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty())
            throw new RuntimeException("User not found");

        User user = userOpt.get();
        List<LoanApplication> applications = loanApplicationRepository.findByUserId(userId);

        DashboardResponse response = new DashboardResponse();
        response.setUserId(userId);
        response.setEmail(user.getEmail());
        response.setApplications(applications);

        Optional<UserTrustScore> trustOpt = trustScoreRepository.findByUserId(userId);
        if (trustOpt.isPresent()) {
            response.setTrustScore(trustOpt.get().getScore());
            int score = trustOpt.get().getScore();
            if (score >= 80)
                response.setTrustStatus("Premium");
            else if (score >= 60)
                response.setTrustStatus("Trusted");
            else
                response.setTrustStatus("Reliable");
        }

        return response;
    }

    // Get all loan schemes
    public List<LoanScheme> getAllSchemes() {
        return loanSchemeRepository.findAll();
    }

    // Get payments for a loan
    public List<Payment> getPaymentsByLoan(int loanId) {
        return paymentRepository.findByLoanId(loanId);
    }

    // Get loan by application id
    public Optional<Loan> getLoanByApplicationId(int applicationId) {
        return loanRepository.findByApplicationId(applicationId);
    }

    // Get repayment timeline for a loan
    public List<java.util.Map<String, Object>> getRepaymentTimeline(int loanId) {
        Optional<Loan> loanOpt = loanRepository.findById(loanId);
        if (loanOpt.isEmpty())
            throw new RuntimeException("Loan not found");

        Loan loan = loanOpt.get();
        List<Payment> payments = paymentRepository.findByLoanId(loanId);
        double totalAmount = loan.getApprovedAmount().doubleValue();
        double monthlyPayment = Math.round(totalAmount / 12.0);

        // Count payments made — mark first N months as paid
        int paymentsMade = payments.size();

        List<java.util.Map<String, Object>> timeline = new java.util.ArrayList<>();
        double remaining = totalAmount;

        for (int month = 1; month <= 12; month++) {
            java.util.Map<String, Object> entry = new java.util.HashMap<>();
            entry.put("month", month);
            entry.put("dueDate", loan.getApprovalDate().plusMonths(month).toString());
            entry.put("amount", (long) monthlyPayment);
            remaining -= monthlyPayment;
            entry.put("remainingBalance", Math.max(0, Math.round(remaining)));
            entry.put("paid", month <= paymentsMade);
            timeline.add(entry);
        }
        return timeline;
    }
}