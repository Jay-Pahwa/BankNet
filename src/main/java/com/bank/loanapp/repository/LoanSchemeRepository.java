package com.bank.loanapp.repository;

import com.bank.loanapp.entity.LoanScheme;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanSchemeRepository extends JpaRepository<LoanScheme, Integer> {
}