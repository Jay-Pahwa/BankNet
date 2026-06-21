package com.bank.loanapp.repository;

import com.bank.loanapp.entity.AccessRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface AccessRequestRepository extends JpaRepository<AccessRequest, Integer> {
    List<AccessRequest> findByStatus(String status);

    Optional<AccessRequest> findByEmail(String email);
}