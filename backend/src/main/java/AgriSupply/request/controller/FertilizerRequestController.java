package AgriSupply.request.controller;

import AgriSupply.request.entity.FertilizerRequest;
import AgriSupply.request.service.FertilizerRequestService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/requests")
@CrossOrigin(origins = "*")
public class FertilizerRequestController {

    private final FertilizerRequestService service;

    public FertilizerRequestController(FertilizerRequestService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<FertilizerRequest> createRequest(
            @Valid @RequestBody FertilizerRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.createRequest(request));
    }

    @GetMapping
    public ResponseEntity<List<FertilizerRequest>> getAllRequests() {
        return ResponseEntity.ok(service.getAllRequests());
    }

    @PutMapping("/{id}/approve")
    public ResponseEntity<FertilizerRequest> approveRequest(
            @PathVariable Long id) {
        return ResponseEntity.ok(service.approveRequest(id));
    }

    @PutMapping("/{id}/reject")
    public ResponseEntity<FertilizerRequest> rejectRequest(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        return ResponseEntity.ok(
                service.rejectRequest(id, body.get("rejectionReason")));
    }
}