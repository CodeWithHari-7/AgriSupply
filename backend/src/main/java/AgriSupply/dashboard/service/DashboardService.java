package AgriSupply.dashboard.service;

import AgriSupply.farmer.repository.FarmerRepository;
import AgriSupply.fertilizer.repository.FertilizerRepository;
import AgriSupply.request.repository.FertilizerRequestRepository;
import AgriSupply.fertilizer.entity.Fertilizer;
import AgriSupply.request.entity.FertilizerRequest;

import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    private final FarmerRepository farmerRepository;
    private final FertilizerRepository fertilizerRepository;
    private final FertilizerRequestRepository requestRepository;

    public DashboardService(
            FarmerRepository farmerRepository,
            FertilizerRepository fertilizerRepository,
            FertilizerRequestRepository requestRepository) {

        this.farmerRepository = farmerRepository;
        this.fertilizerRepository = fertilizerRepository;
        this.requestRepository = requestRepository;
    }

    public Map<String, Long> getSummary() {

        List<FertilizerRequest> requests = requestRepository.findAll();
        List<Fertilizer> fertilizers = fertilizerRepository.findAll();

        Map<String, Long> summary = new HashMap<>();

        summary.put("totalFarmers", farmerRepository.count());
        summary.put("totalFertilizers", fertilizerRepository.count());
        summary.put("totalRequests", requestRepository.count());

        summary.put("pendingRequests",
                requests.stream()
                        .filter(r -> "PENDING".equals(r.getRequestStatus()))
                        .count());

        summary.put("approvedRequests",
                requests.stream()
                        .filter(r -> "APPROVED".equals(r.getRequestStatus()))
                        .count());

        summary.put("rejectedRequests",
                requests.stream()
                        .filter(r -> "REJECTED".equals(r.getRequestStatus()))
                        .count());

        summary.put("lowStockFertilizers",
                fertilizers.stream()
                        .filter(f -> f.getAvailableQuantity()
                                <= f.getMinimumStockLevel())
                        .count());

        return summary;
    }
}