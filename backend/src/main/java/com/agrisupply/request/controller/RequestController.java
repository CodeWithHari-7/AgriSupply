package com.agrisupply.request.controller;

import com.agrisupply.common.ApiResponse;
import com.agrisupply.request.model.CreateFertilizerRequest;
import com.agrisupply.request.model.RejectRequest;
import com.agrisupply.request.model.RequestResponse;
import com.agrisupply.request.service.RequestService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/requests")
public class RequestController {
    private final RequestService requestService;

    public RequestController(RequestService requestService) {
        this.requestService = requestService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<RequestResponse>> create(
            @Valid @RequestBody CreateFertilizerRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Fertilizer request created successfully",
                        requestService.create(request)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<RequestResponse>>> getAll() {
        return ResponseEntity.ok(ApiResponse.success("Fertilizer requests retrieved successfully",
                requestService.getAll()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<RequestResponse>> getById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Fertilizer request retrieved successfully",
                requestService.getById(id)));
    }

    @PutMapping("/{id}/approve")
    public ResponseEntity<ApiResponse<RequestResponse>> approve(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Fertilizer request approved successfully",
                requestService.approve(id)));
    }

    @PutMapping("/{id}/reject")
    public ResponseEntity<ApiResponse<RequestResponse>> reject(@PathVariable Long id,
            @Valid @RequestBody RejectRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Fertilizer request rejected successfully",
                requestService.reject(id, request)));
    }


}
