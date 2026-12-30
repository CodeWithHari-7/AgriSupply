package AgriSupply.fertilizer.repository;

import AgriSupply.fertilizer.entity.Fertilizer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FertilizerRepository extends JpaRepository<Fertilizer, Long> {
}