package com.agrisupply.farmer.controller;

import com.agrisupply.common.ApiResponse;
import com.agrisupply.farmer.model.Farmer;
import com.agrisupply.farmer.model.FarmerRequest;
import com.agrisupply.farmer.service.FarmerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/farmers")
public class FarmerController {
    private final FarmerService farmerService;

    public FarmerController(FarmerService farmerService) {
        this.farmerService = farmerService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Farmer>> create(@Valid @RequestBody FarmerRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Farmer created successfully", farmerService.create(request)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Farmer>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success("Farmers retrieved successfully", farmerService.getAll()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Farmer>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Farmer retrieved successfully", farmerService.getById(id)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Farmer>> update(@PathVariable Long id,
                                                       @Valid @RequestBody FarmerRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Farmer updated successfully",
                farmerService.update(id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        farmerService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Farmer deleted successfully", null));
    }
}
