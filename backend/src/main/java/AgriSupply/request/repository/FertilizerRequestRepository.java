package AgriSupply.request.repository;

import AgriSupply.request.entity.FertilizerRequest;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FertilizerRequestRepository
        extends JpaRepository<FertilizerRequest, Long> {
}