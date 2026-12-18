package com.ahaancollection.repository;

import com.ahaancollection.entity.Referral;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReferralRepository extends JpaRepository<Referral, Long> {
    List<Referral> findByReferrerUserId(Long referrerUserId);
}
