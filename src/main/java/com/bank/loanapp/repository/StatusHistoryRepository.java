package com.bank.loanapp.repository;

import com.bank.loanapp.entity.StatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface StatusHistoryRepository extends JpaRepository<StatusHistory, Integer> {
    List<StatusHistory> findByApplicationId(int applicationId);
}