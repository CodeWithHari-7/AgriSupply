package AgriSupply.fertilizer.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Entity
@Table(name = "fertilizers")
public class Fertilizer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long fertilizerId;

    @NotBlank
    private String fertilizerName;

    @NotBlank
    private String fertilizerType;

    @NotNull
    @DecimalMin("0.01")
    private BigDecimal price;

    @NotNull
    @Min(0)
    private Integer availableQuantity;

    @NotNull
    @Min(0)
    private Integer minimumStockLevel;

    public Fertilizer() {}

    public Long getFertilizerId() { return fertilizerId; }
    public void setFertilizerId(Long id) { this.fertilizerId = id; }

    public String getFertilizerName() { return fertilizerName; }
    public void setFertilizerName(String name) { this.fertilizerName = name; }

    public String getFertilizerType() { return fertilizerType; }
    public void setFertilizerType(String type) { this.fertilizerType = type; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public Integer getAvailableQuantity() { return availableQuantity; }
    public void setAvailableQuantity(Integer quantity) { this.availableQuantity = quantity; }

    public Integer getMinimumStockLevel() { return minimumStockLevel; }
    public void setMinimumStockLevel(Integer level) { this.minimumStockLevel = level; }
}