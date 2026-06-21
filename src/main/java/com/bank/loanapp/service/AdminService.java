package com.bank.loanapp.service;

import com.bank.loanapp.entity.*;
import com.bank.loanapp.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class AdminService {

    @Autowired
    private LoanApplicationRepository loanApplicationRepository;

    @Autowired
    private LoanRepository loanRepository;

    @Autowired
    private UserTrustScoreRepository trustScoreRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StatusHistoryRepository statusHistoryRepository;

    // Get all applications with risk analysis
    public List<Map<String, Object>> getAllApplicationsWithRisk() {
        List<LoanApplication> applications = loanApplicationRepository.findAll();
        List<Map<String, Object>> result = new ArrayList<>();

        for (LoanApplication app : applications) {
            Map<String, Object> entry = new HashMap<>();
            entry.put("application", app);

            // Add user email
            Optional<User> userOpt = userRepository.findById(app.getUserId());
            userOpt.ifPresent(u -> entry.put("email", u.getEmail()));

            // Add trust score and risk analysis
            Optional<UserTrustScore> trustOpt = trustScoreRepository.findByUserId(app.getUserId());
            if (trustOpt.isPresent()) {
                int score = trustOpt.get().getScore();
                entry.put("trustScore", score);

                // Previous loans count
                List<LoanApplication> prevLoans = loanApplicationRepository.findByUserId(app.getUserId());
                long approvedCount = prevLoans.stream().filter(a -> a.getStatus().equals("approved")).count();
                long rejectedCount = prevLoans.stream().filter(a -> a.getStatus().equals("rejected")).count();
                entry.put("previousApproved", approvedCount);
                entry.put("previousRejected", rejectedCount);

                // Risk recommendation
                String recommendation;
                if (score >= 80 && rejectedCount == 0) {
                    recommendation = "Strong Approve - Premium customer";
                } else if (score >= 60 && approvedCount > rejectedCount) {
                    recommendation = "Recommend Approve - Trusted customer";
                } else if (score < 40) {
                    recommendation = "Recommend Reject - Low trust score";
                } else {
                    recommendation = "Review Carefully - Average risk";
                }
                entry.put("recommendation", recommendation);
            }
            result.add(entry);
        }
        return result;
    }

    // Approve a loan application
    public Map<String, Object> approveApplication(int applicationId, int adminId) {
        Optional<LoanApplication> appOpt = loanApplicationRepository.findById(applicationId);
        if (appOpt.isEmpty()) throw new RuntimeException("Application not found");

        LoanApplication application = appOpt.get();
        String oldStatus = application.getStatus();
        application.setStatus("approved");
        loanApplicationRepository.save(application);

        // Create loan record
        Loan loan = new Loan();
        loan.setApplicationId(applicationId);
        loan.setApprovedAmount(application.getLoanAmount());
        loan.setApprovalDate(LocalDate.now());
        loan.setRepaymentTerms("monthly payments over 12 months");
        loan.setRoi(12.00);
        loan.setInterestRate(12.00);
        loanRepository.save(loan);

        // Save status history
        StatusHistory history = new StatusHistory();
        history.setApplicationId(applicationId);
        history.setOldStatus(oldStatus);
        history.setNewStatus("approved");
        history.setChangeDate(LocalDate.now());
        statusHistoryRepository.save(history);

        // Update trust score +10
        updateTrustScore(application.getUserId(), 10);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Loan approved successfully");
        response.put("loanId", loan.getLoanId());
        return response;
    }

    // Reject a loan application
    public Map<String, Object> rejectApplication(int applicationId, int adminId) {
        Optional<LoanApplication> appOpt = loanApplicationRepository.findById(applicationId);
        if (appOpt.isEmpty()) throw new RuntimeException("Application not found");

        LoanApplication application = appOpt.get();
        String oldStatus = application.getStatus();
        application.setStatus("rejected");
        loanApplicationRepository.save(application);

        // Save status history
        StatusHistory history = new StatusHistory();
        history.setApplicationId(applicationId);
        history.setOldStatus(oldStatus);
        history.setNewStatus("rejected");
        history.setChangeDate(LocalDate.now());
        statusHistoryRepository.save(history);

        // Update trust score -5
        updateTrustScore(application.getUserId(), -5);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Loan rejected");
        return response;
    }

    // Update trust score
    private void updateTrustScore(int userId, int delta) {
        Optional<UserTrustScore> trustOpt = trustScoreRepository.findByUserId(userId);
        if (trustOpt.isPresent()) {
            UserTrustScore trust = trustOpt.get();
            int newScore = Math.min(100, Math.max(0, trust.getScore() + delta));
            trust.setScore(newScore);
            trust.setLastUpdated(LocalDate.now());
            trustScoreRepository.save(trust);
        }
    }

    // Get all users with trust scores
    public List<Map<String, Object>> getAllUsersWithScores() {
        List<User> users = userRepository.findAll();
        List<Map<String, Object>> result = new ArrayList<>();

        for (User user : users) {
            Map<String, Object> entry = new HashMap<>();
            entry.put("userId", user.getUserId());
            entry.put("email", user.getEmail());

            Optional<UserTrustScore> trustOpt = trustScoreRepository.findByUserId(user.getUserId());
            if (trustOpt.isPresent()) {
                entry.put("trustScore", trustOpt.get().getScore());
                entry.put("lastUpdated", trustOpt.get().getLastUpdated());
            } else {
                entry.put("trustScore", "N/A");
            }
            result.add(entry);
        }
        return result;
    }
}