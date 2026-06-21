package com.bank.loanapp.repository;

import com.bank.loanapp.entity.Loan;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface LoanRepository extends JpaRepository<Loan, Integer> {
    Optional<Loan> findByApplicationId(int applicationId);
}