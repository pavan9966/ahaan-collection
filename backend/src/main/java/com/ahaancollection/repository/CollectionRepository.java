package com.ahaancollection.repository;

import com.ahaancollection.entity.Collection;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CollectionRepository extends JpaRepository<Collection, Long> {
    Optional<Collection> findBySlug(String slug);
    List<Collection> findByActiveTrueOrderBySortOrderAsc();
}
