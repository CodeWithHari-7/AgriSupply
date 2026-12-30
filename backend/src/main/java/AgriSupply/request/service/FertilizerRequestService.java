package AgriSupply.request.service;

import AgriSupply.request.entity.FertilizerRequest;
import AgriSupply.request.repository.FertilizerRequestRepository;
import AgriSupply.farmer.repository.FarmerRepository;
import AgriSupply.fertilizer.repository.FertilizerRepository;
import AgriSupply.fertilizer.entity.Fertilizer;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class FertilizerRequestService {

    private final FertilizerRequestRepository requestRepository;
    private final FarmerRepository farmerRepository;
    private final FertilizerRepository fertilizerRepository;

    public FertilizerRequestService(
            FertilizerRequestRepository requestRepository,
            FarmerRepository farmerRepository,
            FertilizerRepository fertilizerRepository) {
        this.requestRepository = requestRepository;
        this.farmerRepository = farmerRepository;
        this.fertilizerRepository = fertilizerRepository;
    }

    public FertilizerRequest createRequest(FertilizerRequest request) {

        farmerRepository.findById(request.getFarmerId())
                .orElseThrow(() -> new RuntimeException("Farmer not found"));

        fertilizerRepository.findById(request.getFertilizerId())
                .orElseThrow(() -> new RuntimeException("Fertilizer not found"));

        request.setRequestDate(LocalDateTime.now());
        request.setRequestStatus("PENDING");

        return requestRepository.save(request);
    }

    public List<FertilizerRequest> getAllRequests() {
        return requestRepository.findAll();
    }

    @Transactional
    public FertilizerRequest approveRequest(Long id) {

        FertilizerRequest request = requestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        if (!"PENDING".equals(request.getRequestStatus())) {
            throw new RuntimeException("Request already processed");
        }

        Fertilizer fertilizer = fertilizerRepository.findById(
                request.getFertilizerId())
                .orElseThrow(() -> new RuntimeException("Fertilizer not found"));

        if (fertilizer.getAvailableQuantity() < request.getRequestedQuantity()) {
            throw new RuntimeException("Insufficient fertilizer stock");
        }

        fertilizer.setAvailableQuantity(
                fertilizer.getAvailableQuantity() - request.getRequestedQuantity());

        fertilizerRepository.save(fertilizer);

        request.setRequestStatus("APPROVED");

        return requestRepository.save(request);
    }

    public FertilizerRequest rejectRequest(Long id, String reason) {

        FertilizerRequest request = requestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        if (!"PENDING".equals(request.getRequestStatus())) {
            throw new RuntimeException("Request already processed");
        }

        if (reason == null || reason.isBlank()) {
            throw new RuntimeException("Rejection reason is required");
        }

        request.setRequestStatus("REJECTED");
        request.setRejectionReason(reason);

        return requestRepository.save(request);
    }
}