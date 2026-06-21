package com.bank.loanapp.repository;

import com.bank.loanapp.entity.UserTrustScore;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserTrustScoreRepository extends JpaRepository<UserTrustScore, Integer> {
    Optional<UserTrustScore> findByUserId(int userId);
}