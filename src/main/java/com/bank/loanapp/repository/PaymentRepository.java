package com.bank.loanapp.repository;

import com.bank.loanapp.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Integer> {
    List<Payment> findByLoanId(int loanId);
}