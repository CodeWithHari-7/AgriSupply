package AgriSupply.fertilizer.controller;

import AgriSupply.fertilizer.entity.Fertilizer;
import AgriSupply.fertilizer.service.FertilizerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/fertilizers")
@CrossOrigin(origins = "*")
public class FertilizerController {

    private final FertilizerService service;

    public FertilizerController(FertilizerService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Fertilizer> addFertilizer(
            @Valid @RequestBody Fertilizer fertilizer) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.addFertilizer(fertilizer));
    }

    @GetMapping
    public ResponseEntity<List<Fertilizer>> getAllFertilizers() {
        return ResponseEntity.ok(service.getAllFertilizers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Fertilizer> getFertilizerById(
            @PathVariable Long id) {
        return ResponseEntity.ok(service.getFertilizerById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Fertilizer> updateFertilizer(
            @PathVariable Long id,
            @Valid @RequestBody Fertilizer fertilizer) {
        return ResponseEntity.ok(service.updateFertilizer(id, fertilizer));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteFertilizer(
            @PathVariable Long id) {
        service.deleteFertilizer(id);
        return ResponseEntity.ok("Fertilizer deleted successfully");
    }

    @GetMapping("/low-stock")
    public ResponseEntity<List<Fertilizer>> getLowStockFertilizers() {
        return ResponseEntity.ok(service.getLowStockFertilizers());
    }
}