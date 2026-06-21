package com.bank.loanapp.controller;

import com.bank.loanapp.dto.LoginRequest;
import com.bank.loanapp.dto.LoginResponse;
import com.bank.loanapp.entity.AccessRequest;
import com.bank.loanapp.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            LoginResponse response = authService.login(request);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/request-access")
    public ResponseEntity<?> requestAccess(@RequestBody Map<String, String> request) {
        try {
            return ResponseEntity.ok(authService.requestAccess(request));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/admin/requests")
    public ResponseEntity<List<AccessRequest>> getAllRequests() {
        return ResponseEntity.ok(authService.getAllRequests());
    }

    @PostMapping("/admin/approve/{requestId}")
    public ResponseEntity<?> approveRequest(@PathVariable int requestId) {
        try {
            return ResponseEntity.ok(authService.approveRequest(requestId));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/admin/reject/{requestId}")
    public ResponseEntity<?> rejectRequest(@PathVariable int requestId) {
        try {
            return ResponseEntity.ok(authService.rejectRequest(requestId));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}