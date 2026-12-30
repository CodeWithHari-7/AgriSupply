package com.agrisupply.fertilizer.service;

import com.agrisupply.common.ConflictException;
import com.agrisupply.common.ResourceNotFoundException;
import com.agrisupply.fertilizer.model.Fertilizer;
import com.agrisupply.fertilizer.model.FertilizerRequest;
import com.agrisupply.fertilizer.repository.FertilizerRepository;
import com.agrisupply.request.repository.FertilizerRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FertilizerService {
    private final FertilizerRepository fertilizerRepository;
    private final FertilizerRequestRepository requestRepository;

    public FertilizerService(FertilizerRepository fertilizerRepository,
                             FertilizerRequestRepository requestRepository) {
        this.fertilizerRepository = fertilizerRepository;
        this.requestRepository = requestRepository;
    }

    @Transactional
    public Fertilizer create(FertilizerRequest request) {
        Fertilizer fertilizer = new Fertilizer();
        copyFields(request, fertilizer);
        return fertilizerRepository.save(fertilizer);
    }

    @Transactional(readOnly = true)
    public List<Fertilizer> getAll() {
        return fertilizerRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Fertilizer getById(Long id) {
        return fertilizerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fertilizer not found"));
    }

    @Transactional
    public Fertilizer update(Long id, FertilizerRequest request) {
        Fertilizer fertilizer = getById(id);
        copyFields(request, fertilizer);
        return fertilizerRepository.save(fertilizer);
    }

    @Transactional
    public void delete(Long id) {
        Fertilizer fertilizer = getById(id);
        if (requestRepository.existsByFertilizer_FertilizerId(id)) {
            throw new ConflictException("Fertilizer has existing requests and cannot be deleted");
        }
        fertilizerRepository.delete(fertilizer);
    }

    @Transactional(readOnly = true)
    public List<Fertilizer> getLowStock() {
        return fertilizerRepository.findLowStock();
    }

    private void copyFields(FertilizerRequest request, Fertilizer fertilizer) {
        fertilizer.setFertilizerName(request.fertilizerName().trim());
        fertilizer.setFertilizerType(request.fertilizerType().trim());
        fertilizer.setPrice(request.price());
        fertilizer.setAvailableQuantity(request.availableQuantity());
        fertilizer.setMinimumStockLevel(request.minimumStockLevel());
    }
}
