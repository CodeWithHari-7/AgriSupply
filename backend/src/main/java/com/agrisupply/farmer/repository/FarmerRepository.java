package com.agrisupply.farmer.repository;

import com.agrisupply.farmer.model.Farmer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FarmerRepository extends JpaRepository<Farmer, Long> {
    boolean existsByPhoneNumber(String phoneNumber);
    boolean existsByPhoneNumberAndFarmerIdNot(String phoneNumber, Long farmerId);
}
