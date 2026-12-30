package com.agrisupply.fertilizer.repository;

import com.agrisupply.fertilizer.model.Fertilizer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FertilizerRepository extends JpaRepository<Fertilizer, Long> {
    @Query("select f from Fertilizer f where f.availableQuantity <= f.minimumStockLevel")
    List<Fertilizer> findLowStock();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select f from Fertilizer f where f.fertilizerId = :id")
    Optional<Fertilizer> findByIdForUpdate(@Param("id") Long id);
}
