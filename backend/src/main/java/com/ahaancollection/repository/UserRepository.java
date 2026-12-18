package com.ahaancollection.repository;

import com.ahaancollection.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    Optional<User> findByPhone(String phone);
    Optional<User> findBySocialProviderAndSocialProviderId(String socialProvider, String socialProviderId);
    boolean existsByEmail(String email);
    boolean existsByPhone(String phone);
}
