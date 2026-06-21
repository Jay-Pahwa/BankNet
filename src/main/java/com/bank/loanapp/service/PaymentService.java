package com.bank.loanapp.service;

import com.bank.loanapp.dto.PaymentRequest;
import com.bank.loanapp.entity.Payment;
import com.bank.loanapp.entity.UserTrustScore;
import com.bank.loanapp.repository.PaymentRepository;
import com.bank.loanapp.repository.UserTrustScoreRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private UserTrustScoreRepository trustScoreRepository;

    public Map<String, Object> makePayment(PaymentRequest request) {
        // Save payment
        Payment payment = new Payment();
        payment.setLoanId(request.getLoanId());
        payment.setAmount(BigDecimal.valueOf(request.getAmount()));
        payment.setPaymentDate(LocalDate.now());
        payment.setIsEarly(request.getIsEarly());
        paymentRepository.save(payment);

        // Update trust score
        int scoreBonus = request.getIsEarly() == 1 ? 5 : 2;
        Optional<UserTrustScore> trustOpt = trustScoreRepository.findByUserId(request.getUserId());
        int newScore = 50;
        if (trustOpt.isPresent()) {
            UserTrustScore trust = trustOpt.get();
            newScore = Math.min(100, trust.getScore() + scoreBonus);
            trust.setScore(newScore);
            trust.setLastUpdated(LocalDate.now());
            trustScoreRepository.save(trust);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Payment successful");
        response.put("paymentId", payment.getPaymentId());
        response.put("scoreBonus", scoreBonus);
        response.put("newTrustScore", newScore);
        response.put("isEarly", request.getIsEarly() == 1);
        return response;
    }
}