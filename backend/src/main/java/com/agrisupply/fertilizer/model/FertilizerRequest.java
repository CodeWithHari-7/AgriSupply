package com.agrisupply.fertilizer.model;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record FertilizerRequest(
        @NotBlank(message = "Fertilizer name is required") String fertilizerName,
        @NotBlank(message = "Fertilizer type is required") String fertilizerType,
        @NotNull(message = "Price is required")
        @DecimalMin(value = "0.0", message = "Price must be greater than or equal to 0")
        BigDecimal price,
        @NotNull(message = "Available quantity is required")
        @Min(value = 0, message = "Available quantity must be greater than or equal to 0")
        Integer availableQuantity,
        @NotNull(message = "Minimum stock level is required")
        @Min(value = 0, message = "Minimum stock level must be greater than or equal to 0")
        Integer minimumStockLevel
) {}
