package com.ahaancollection.repository;

import com.ahaancollection.entity.StitchingMeasurement;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface StitchingMeasurementRepository extends JpaRepository<StitchingMeasurement, Long> {
    List<StitchingMeasurement> findByUserIdOrderByCreatedAtDesc(Long userId);
}
