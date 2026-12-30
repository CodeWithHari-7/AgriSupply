package AgriSupply.fertilizer.service;

import AgriSupply.fertilizer.entity.Fertilizer;
import AgriSupply.fertilizer.repository.FertilizerRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class FertilizerService {

    private final FertilizerRepository repository;

    public FertilizerService(FertilizerRepository repository) {
        this.repository = repository;
    }

    public Fertilizer addFertilizer(Fertilizer fertilizer) {
        return repository.save(fertilizer);
    }

    public List<Fertilizer> getAllFertilizers() {
        return repository.findAll();
    }

    public Fertilizer getFertilizerById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Fertilizer not found"));
    }

    public Fertilizer updateFertilizer(Long id, Fertilizer updated) {
        Fertilizer fertilizer = getFertilizerById(id);

        fertilizer.setFertilizerName(updated.getFertilizerName());
        fertilizer.setFertilizerType(updated.getFertilizerType());
        fertilizer.setPrice(updated.getPrice());
        fertilizer.setAvailableQuantity(updated.getAvailableQuantity());
        fertilizer.setMinimumStockLevel(updated.getMinimumStockLevel());

        return repository.save(fertilizer);
    }

    public void deleteFertilizer(Long id) {
        repository.delete(getFertilizerById(id));
    }

    public List<Fertilizer> getLowStockFertilizers() {
        return repository.findAll().stream()
                .filter(f -> f.getAvailableQuantity() <= f.getMinimumStockLevel())
                .toList();
    }
}