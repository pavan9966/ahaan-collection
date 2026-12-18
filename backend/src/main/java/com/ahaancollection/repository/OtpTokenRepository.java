package com.ahaancollection.repository;

import com.ahaancollection.entity.OtpToken;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface OtpTokenRepository extends JpaRepository<OtpToken, Long> {
    Optional<OtpToken> findTopByIdentifierAndPurposeAndUsedFalseOrderByCreatedAtDesc(String identifier, String purpose);
}
