package com.ahaancollection.repository;

import com.ahaancollection.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {
    Optional<Product> findBySlug(String slug);

    @Query("SELECT DISTINCT p FROM Product p JOIN p.collections c WHERE c.slug = :slug AND p.status = 'PUBLISHED'")
    List<Product> findByCollectionSlug(@Param("slug") String slug);

    @Query("SELECT p FROM Product p WHERE p.status = 'PUBLISHED' AND (LOWER(p.name) LIKE LOWER(CONCAT('%', :q, '%')) OR LOWER(p.fabric) LIKE LOWER(CONCAT('%', :q, '%')) OR LOWER(p.occasion) LIKE LOWER(CONCAT('%', :q, '%')))")
    List<Product> quickSearch(@Param("q") String query);

    List<Product> findTop8ByStatusAndCategoryIdAndIdNotOrderByPopularityScoreDesc(String status, Long categoryId, Long id);
}
