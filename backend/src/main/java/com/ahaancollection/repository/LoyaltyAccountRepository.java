package com.ahaancollection.repository;

import com.ahaancollection.entity.LoyaltyAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface LoyaltyAccountRepository extends JpaRepository<LoyaltyAccount, Long> {
    Optional<LoyaltyAccount> findByUserId(Long userId);
    Optional<LoyaltyAccount> findByReferralCode(String referralCode);
}
