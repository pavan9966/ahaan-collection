package com.ahaancollection.repository;

import com.ahaancollection.entity.RecentlyViewed;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RecentlyViewedRepository extends JpaRepository<RecentlyViewed, Long> {
    List<RecentlyViewed> findTop12ByUserIdOrderByViewedAtDesc(Long userId);
    List<RecentlyViewed> findTop12BySessionIdOrderByViewedAtDesc(String sessionId);
}
