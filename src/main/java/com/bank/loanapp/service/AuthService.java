package com.bank.loanapp.service;

import com.bank.loanapp.dto.LoginRequest;
import com.bank.loanapp.dto.LoginResponse;
import com.bank.loanapp.entity.AccessRequest;
import com.bank.loanapp.entity.User;
import com.bank.loanapp.entity.UserTrustScore;
import com.bank.loanapp.repository.AccessRequestRepository;
import com.bank.loanapp.repository.UserRepository;
import com.bank.loanapp.repository.UserTrustScoreRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Map;
import java.util.HashMap;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserTrustScoreRepository trustScoreRepository;

    @Autowired
    private AccessRequestRepository accessRequestRepository;

    private static final int ADMIN_USER_ID = 1;

    public LoginResponse login(LoginRequest request) {
        Optional<User> userOpt = userRepository.findByEmailAndPassword(
                request.getEmail(), request.getPassword());

        if (userOpt.isEmpty()) {
            throw new RuntimeException("Invalid email or password");
        }

        User user = userOpt.get();

        if ("pending".equals(user.getStatus()) || user.getStatus() == null) {
            throw new RuntimeException("Your account is pending admin approval.");
        }
        if ("rejected".equals(user.getStatus())) {
            throw new RuntimeException("Your account access has been denied. Contact the bank.");
        }

        String role = (user.getUserId() == ADMIN_USER_ID) ? "ADMIN" : "USER";
        return new LoginResponse(user.getUserId(), user.getEmail(), role, "Login successful");
    }

    // User requests access - goes to admin for approval
    public String requestAccess(Map<String, String> request) {
        String email = request.get("email");
        String password = request.get("password");
        String fullName = request.get("fullName");
        String phone = request.get("phone");

        // Check if already registered
        Optional<User> existingUser = userRepository.findByEmail(email);
        if (existingUser.isPresent()) {
            throw new RuntimeException("Email already registered.");
        }

        // Check if already requested
        Optional<AccessRequest> existingReq = accessRequestRepository.findByEmail(email);
        if (existingReq.isPresent()) {
            String status = existingReq.get().getStatus();
            if ("pending".equals(status)) {
                throw new RuntimeException("You already have a pending request. Please wait for admin approval.");
            }
        }

        AccessRequest req = new AccessRequest();
        req.setFullName(fullName);
        req.setEmail(email);
        req.setPhone(phone);
        req.setPassword(password);
        req.setRequestDate(LocalDate.now());
        req.setStatus("pending");
        accessRequestRepository.save(req);

        return "Access request submitted! Admin will review and approve your account.";
    }

    // Admin gets all pending requests
    public List<AccessRequest> getPendingRequests() {
        return accessRequestRepository.findByStatus("pending");
    }

    // Admin gets all requests
    public List<AccessRequest> getAllRequests() {
        return accessRequestRepository.findAll();
    }

    // Admin approves a request
    public Map<String, Object> approveRequest(int requestId) {
        Optional<AccessRequest> reqOpt = accessRequestRepository.findById(requestId);
        if (reqOpt.isEmpty())
            throw new RuntimeException("Request not found");

        AccessRequest req = reqOpt.get();

        // Create actual user
        User user = new User();
        user.setEmail(req.getEmail());
        user.setPassword(req.getPassword());
        user.setFullName(req.getFullName());
        user.setPhone(req.getPhone());
        user.setStatus("active");
        User saved = userRepository.save(user);

        // Initialize trust score
        UserTrustScore trust = new UserTrustScore();
        trust.setUserId(saved.getUserId());
        trust.setScore(50);
        trust.setLastUpdated(LocalDate.now());
        trustScoreRepository.save(trust);

        // Update request status
        req.setStatus("approved");
        accessRequestRepository.save(req);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "User approved and account created");
        response.put("userId", saved.getUserId());
        return response;
    }

    // Admin rejects a request
    public String rejectRequest(int requestId) {
        Optional<AccessRequest> reqOpt = accessRequestRepository.findById(requestId);
        if (reqOpt.isEmpty())
            throw new RuntimeException("Request not found");
        AccessRequest req = reqOpt.get();
        req.setStatus("rejected");
        accessRequestRepository.save(req);
        return "Request rejected";
    }
}