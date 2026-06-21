package com.bank.loanapp.dto;

import com.bank.loanapp.entity.LoanApplication;
import java.util.List;

public class DashboardResponse {
    private int userId;
    private String email;
    private int trustScore;
    private String trustStatus;
    private List<LoanApplication> applications;

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public int getTrustScore() { return trustScore; }
    public void setTrustScore(int trustScore) { this.trustScore = trustScore; }
    public String getTrustStatus() { return trustStatus; }
    public void setTrustStatus(String trustStatus) { this.trustStatus = trustStatus; }
    public List<LoanApplication> getApplications() { return applications; }
    public void setApplications(List<LoanApplication> applications) { this.applications = applications; }
}