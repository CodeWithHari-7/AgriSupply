package com.agrisupply.farmer.service;

import com.agrisupply.common.ConflictException;
import com.agrisupply.common.ResourceNotFoundException;
import com.agrisupply.farmer.model.Farmer;
import com.agrisupply.farmer.model.FarmerRequest;
import com.agrisupply.farmer.repository.FarmerRepository;
import com.agrisupply.request.repository.FertilizerRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FarmerService {
    private final FarmerRepository farmerRepository;
    private final FertilizerRequestRepository requestRepository;

    public FarmerService(FarmerRepository farmerRepository,
                         FertilizerRequestRepository requestRepository) {
        this.farmerRepository = farmerRepository;
        this.requestRepository = requestRepository;
    }

    @Transactional
    public Farmer create(FarmerRequest request) {
        if (farmerRepository.existsByPhoneNumber(request.phoneNumber())) {
            throw new ConflictException("Farmer phone number already exists");
        }
        Farmer farmer = new Farmer();
        copyFields(request, farmer);
        return farmerRepository.save(farmer);
    }

    @Transactional(readOnly = true)
    public List<Farmer> getAll() {
        return farmerRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Farmer getById(Long id) {
        return farmerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Farmer not found"));
    }

    @Transactional
    public Farmer update(Long id, FarmerRequest request) {
        Farmer farmer = getById(id);
        if (farmerRepository.existsByPhoneNumberAndFarmerIdNot(request.phoneNumber(), id)) {
            throw new ConflictException("Farmer phone number already exists");
        }
        copyFields(request, farmer);
        return farmerRepository.save(farmer);
    }

    @Transactional
    public void delete(Long id) {
        Farmer farmer = getById(id);
        if (requestRepository.existsByFarmer_FarmerId(id)) {
            throw new ConflictException("Farmer has existing fertilizer requests and cannot be deleted");
        }
        farmerRepository.delete(farmer);
    }

    private void copyFields(FarmerRequest request, Farmer farmer) {
        farmer.setFarmerName(request.farmerName().trim());
        farmer.setPhoneNumber(request.phoneNumber());
        farmer.setAddress(request.address().trim());
        farmer.setVillage(request.village().trim());
    }
}
