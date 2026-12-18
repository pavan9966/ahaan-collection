package com.ahaancollection.repository;

import com.ahaancollection.entity.ServiceablePincode;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ServiceablePincodeRepository extends JpaRepository<ServiceablePincode, String> {
}
