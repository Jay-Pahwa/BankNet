package com.bank.loanapp.repository;

import com.bank.loanapp.entity.LoanApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LoanApplicationRepository extends JpaRepository<LoanApplication, Integer> {
    List<LoanApplication> findByUserId(int userId);
    List<LoanApplication> findByStatus(String status);
}