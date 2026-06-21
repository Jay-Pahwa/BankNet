package com.bank.loanapp.dto;

public class PaymentRequest {
    private int loanId;
    private double amount;
    private int isEarly;
    private int userId;

    public int getLoanId() {
        return loanId;
    }

    public void setLoanId(int loanId) {
        this.loanId = loanId;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public int getIsEarly() {
        return isEarly;
    }

    public void setIsEarly(int isEarly) {
        this.isEarly = isEarly;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }
}