package com.agrisupply.request.repository;

import com.agrisupply.request.model.FertilizerRequest;
import com.agrisupply.request.model.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;

public interface FertilizerRequestRepository extends JpaRepository<FertilizerRequest, Long> {
    boolean existsByFarmer_FarmerId(Long farmerId);
    boolean existsByFertilizer_FertilizerId(Long fertilizerId);
    long countByRequestStatus(RequestStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from FertilizerRequest r where r.requestId = :id")
    Optional<FertilizerRequest> findByIdForUpdate(@Param("id") Long id);
}
