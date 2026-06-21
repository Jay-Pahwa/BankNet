package com.bank.loanapp.controller;

import com.bank.loanapp.dto.PaymentRequest;
import com.bank.loanapp.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@CrossOrigin(origins = "*")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @PostMapping("/make")
    public ResponseEntity<?> makePayment(@RequestBody PaymentRequest request) {
        try {
            return ResponseEntity.ok(paymentService.makePayment(request));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}