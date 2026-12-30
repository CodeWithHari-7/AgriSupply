
package AgriSupply.farmer.service;

import AgriSupply.farmer.entity.Farmer;
import AgriSupply.farmer.repository.FarmerRepository;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class FarmerService {

    private final FarmerRepository farmerRepository;

    public FarmerService(FarmerRepository farmerRepository) {
        this.farmerRepository = farmerRepository;
    }

    public Farmer addFarmer(Farmer farmer) {

        if (farmerRepository.existsByPhoneNumber(farmer.getPhoneNumber())) {
            throw new RuntimeException("Phone number already exists");
        }

        return farmerRepository.save(farmer);
    }

    public List<Farmer> getAllFarmers() {
        return farmerRepository.findAll();
    }

    public Optional<Farmer> getFarmerById(Long id) {
        return farmerRepository.findById(id);
    }

    public Farmer updateFarmer(Long id, Farmer updatedFarmer) {

        Farmer farmer = farmerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Farmer not found"));

        Optional<Farmer> existingFarmer =
                farmerRepository.findByPhoneNumber(updatedFarmer.getPhoneNumber());

        if (existingFarmer.isPresent()
                && !existingFarmer.get().getFarmerId().equals(id)) {
            throw new RuntimeException("Phone number already exists");
        }

        farmer.setFarmerName(updatedFarmer.getFarmerName());
        farmer.setPhoneNumber(updatedFarmer.getPhoneNumber());
        farmer.setAddress(updatedFarmer.getAddress());
        farmer.setVillage(updatedFarmer.getVillage());

        return farmerRepository.save(farmer);
    }

    public void deleteFarmer(Long id) {

        Farmer farmer = farmerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Farmer not found"));

        farmerRepository.delete(farmer);
    }
}
