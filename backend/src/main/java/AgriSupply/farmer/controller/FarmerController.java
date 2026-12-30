
package AgriSupply.farmer.controller;

import AgriSupply.farmer.entity.Farmer;
import AgriSupply.farmer.service.FarmerService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/farmers")
@CrossOrigin(origins = "*")
public class FarmerController {

    private final FarmerService farmerService;

    public FarmerController(FarmerService farmerService) {
        this.farmerService = farmerService;
    }

    @PostMapping
    public ResponseEntity<Farmer> addFarmer(@Valid @RequestBody Farmer farmer) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(farmerService.addFarmer(farmer));
    }

    @GetMapping
    public ResponseEntity<List<Farmer>> getAllFarmers() {
        return ResponseEntity.ok(farmerService.getAllFarmers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Farmer> getFarmerById(@PathVariable Long id) {

        Optional<Farmer> farmer = farmerService.getFarmerById(id);

        return farmer.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Farmer> updateFarmer(
            @PathVariable Long id,
            @Valid @RequestBody Farmer farmer) {

        return ResponseEntity.ok(farmerService.updateFarmer(id, farmer));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteFarmer(@PathVariable Long id) {

        farmerService.deleteFarmer(id);

        return ResponseEntity.ok("Farmer deleted successfully");
    }
}
