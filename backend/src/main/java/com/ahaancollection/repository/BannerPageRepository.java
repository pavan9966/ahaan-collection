package com.ahaancollection.repository;

import com.ahaancollection.entity.BannerPage;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface BannerPageRepository extends JpaRepository<BannerPage, Long> {
    List<BannerPage> findByPlacementAndStatusOrderBySortOrderAsc(String placement, String status);
    List<BannerPage> findByPlacementAndStatusOrderByCreatedAtDescIdDesc(String placement, String status);
    List<BannerPage> findByPlacementOrderBySortOrderAscIdAsc(String placement);
    boolean existsBySlug(String slug);
    Optional<BannerPage> findBySlugAndStatus(String slug, String status);
}
