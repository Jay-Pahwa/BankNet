package com.bank.loanapp.controller;

import com.bank.loanapp.service.AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @GetMapping("/applications")
    public ResponseEntity<List<Map<String, Object>>> getAllApplications() {
        return ResponseEntity.ok(adminService.getAllApplicationsWithRisk());
    }

    @PostMapping("/approve/{applicationId}")
    public ResponseEntity<?> approveApplication(
            @PathVariable int applicationId,
            @RequestParam int adminId) {
        try {
            return ResponseEntity.ok(adminService.approveApplication(applicationId, adminId));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/reject/{applicationId}")
    public ResponseEntity<?> rejectApplication(
            @PathVariable int applicationId,
            @RequestParam int adminId) {
        try {
            return ResponseEntity.ok(adminService.rejectApplication(applicationId, adminId));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/users")
    public ResponseEntity<List<Map<String, Object>>> getAllUsers() {
        return ResponseEntity.ok(adminService.getAllUsersWithScores());
    }
}