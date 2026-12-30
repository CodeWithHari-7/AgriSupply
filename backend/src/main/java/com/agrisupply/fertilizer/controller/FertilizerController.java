package com.agrisupply.fertilizer.controller;

import com.agrisupply.common.ApiResponse;
import com.agrisupply.fertilizer.model.Fertilizer;
import com.agrisupply.fertilizer.model.FertilizerRequest;
import com.agrisupply.fertilizer.service.FertilizerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/fertilizers")
public class FertilizerController {
    private final FertilizerService fertilizerService;

    public FertilizerController(FertilizerService fertilizerService) {
        this.fertilizerService = fertilizerService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Fertilizer>> create(@Valid @RequestBody FertilizerRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Fertilizer created successfully", fertilizerService.create(request)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Fertilizer>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success("Fertilizers retrieved successfully", fertilizerService.getAll()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Fertilizer>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Fertilizer retrieved successfully",
                fertilizerService.getById(id)));
    }

    @GetMapping("/low-stock")
    public ResponseEntity<ApiResponse<List<Fertilizer>>> getLowStock() {
        return ResponseEntity.ok(ApiResponse.success("Low-stock fertilizers retrieved successfully",
                fertilizerService.getLowStock()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Fertilizer>> update(@PathVariable Long id,
                                                           @Valid @RequestBody FertilizerRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Fertilizer updated successfully",
                fertilizerService.update(id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id) {
        fertilizerService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Fertilizer deleted successfully", null));
    }
}
