package com.bank.loanapp.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "user_trust_score")
public class UserTrustScore {
    @Id
    @Column(name = "user_id")
    private int userId;

    private int score;

    @Column(name = "last_updated")
    private LocalDate lastUpdated;

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public LocalDate getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(LocalDate lastUpdated) {
        this.lastUpdated = lastUpdated;
    }
}