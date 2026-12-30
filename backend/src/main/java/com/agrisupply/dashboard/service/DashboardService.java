package com.agrisupply.dashboard.service;

import com.agrisupply.dashboard.model.DashboardSummary;
import com.agrisupply.farmer.repository.FarmerRepository;
import com.agrisupply.fertilizer.repository.FertilizerRepository;
import com.agrisupply.request.model.RequestStatus;
import com.agrisupply.request.repository.FertilizerRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DashboardService {
    private final FarmerRepository farmerRepository;
    private final FertilizerRepository fertilizerRepository;
    private final FertilizerRequestRepository requestRepository;

    public DashboardService(FarmerRepository farmerRepository,
                            FertilizerRepository fertilizerRepository,
                            FertilizerRequestRepository requestRepository) {
        this.farmerRepository = farmerRepository;
        this.fertilizerRepository = fertilizerRepository;
        this.requestRepository = requestRepository;
    }

    @Transactional(readOnly = true)
    public DashboardSummary getSummary() {
        return new DashboardSummary(
                farmerRepository.count(),
                fertilizerRepository.count(),
                requestRepository.count(),
                requestRepository.countByRequestStatus(RequestStatus.PENDING),
                requestRepository.countByRequestStatus(RequestStatus.APPROVED),
                requestRepository.countByRequestStatus(RequestStatus.REJECTED),
                fertilizerRepository.findLowStock().size()
        );
    }
}
