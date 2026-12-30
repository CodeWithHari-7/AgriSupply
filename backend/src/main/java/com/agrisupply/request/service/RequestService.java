package com.agrisupply.request.service;

import com.agrisupply.common.ConflictException;
import com.agrisupply.common.ResourceNotFoundException;
import com.agrisupply.farmer.model.Farmer;
import com.agrisupply.farmer.repository.FarmerRepository;
import com.agrisupply.fertilizer.model.Fertilizer;
import com.agrisupply.fertilizer.repository.FertilizerRepository;
import com.agrisupply.request.model.*;
import com.agrisupply.request.repository.FertilizerRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RequestService {
    private final FertilizerRequestRepository requestRepository;
    private final FarmerRepository farmerRepository;
    private final FertilizerRepository fertilizerRepository;

    public RequestService(FertilizerRequestRepository requestRepository,
                          FarmerRepository farmerRepository,
                          FertilizerRepository fertilizerRepository) {
        this.requestRepository = requestRepository;
        this.farmerRepository = farmerRepository;
        this.fertilizerRepository = fertilizerRepository;
    }

    @Transactional
    public RequestResponse create(CreateFertilizerRequest input) {
        Farmer farmer = farmerRepository.findById(input.farmerId())
                .orElseThrow(() -> new ResourceNotFoundException("Farmer not found"));
        Fertilizer fertilizer = fertilizerRepository.findById(input.fertilizerId())
                .orElseThrow(() -> new ResourceNotFoundException("Fertilizer not found"));

        FertilizerRequest request = new FertilizerRequest();
        request.setFarmer(farmer);
        request.setFertilizer(fertilizer);
        request.setRequestedQuantity(input.requestedQuantity());
        request.setRequestStatus(RequestStatus.PENDING);
        request.setRejectionReason(null);
        return RequestResponse.from(requestRepository.save(request));
    }

    @Transactional(readOnly = true)
    public List<RequestResponse> getAll() {
        return requestRepository.findAll().stream().map(RequestResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public RequestResponse getById(Long id) {
        return RequestResponse.from(findRequest(id));
    }

    @Transactional
    public RequestResponse approve(Long id) {
        FertilizerRequest request = requestRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fertilizer request not found"));
        ensurePending(request);

        Fertilizer fertilizer = fertilizerRepository.findByIdForUpdate(
                request.getFertilizer().getFertilizerId())
                .orElseThrow(() -> new ResourceNotFoundException("Fertilizer not found"));

        if (fertilizer.getAvailableQuantity() < request.getRequestedQuantity()) {
            throw new ConflictException("Insufficient fertilizer stock");
        }

        fertilizer.setAvailableQuantity(
                fertilizer.getAvailableQuantity() - request.getRequestedQuantity());
        request.setRequestStatus(RequestStatus.APPROVED);
        request.setRejectionReason(null);

        fertilizerRepository.save(fertilizer);
        requestRepository.save(request);
        return RequestResponse.from(request);
    }

    @Transactional
    public RequestResponse reject(Long id, RejectRequest input) {
        FertilizerRequest request = requestRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fertilizer request not found"));
        ensurePending(request);
        request.setRequestStatus(RequestStatus.REJECTED);
        request.setRejectionReason(input.rejectionReason().trim());
        return RequestResponse.from(requestRepository.save(request));
    }

    private FertilizerRequest findRequest(Long id) {
        return requestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fertilizer request not found"));
    }

    private void ensurePending(FertilizerRequest request) {
        if (request.getRequestStatus() != RequestStatus.PENDING) {
            throw new ConflictException("Fertilizer request has already been processed");
        }
    }
}
