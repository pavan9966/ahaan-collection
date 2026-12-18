package com.ahaancollection.repository;

import com.ahaancollection.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    Optional<Category> findBySlug(String slug);
    List<Category> findByActiveTrueOrderBySortOrderAsc();
    List<Category> findByParentIdAndActiveTrueOrderBySortOrderAsc(Long parentId);
}
