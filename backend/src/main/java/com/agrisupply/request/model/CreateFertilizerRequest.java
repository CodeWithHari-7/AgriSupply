package com.agrisupply.request.model;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateFertilizerRequest(
        @NotNull(message = "Farmer ID is required") @Positive(message = "Farmer ID must be positive")
        Long farmerId,
        @NotNull(message = "Fertilizer ID is required") @Positive(message = "Fertilizer ID must be positive")
        Long fertilizerId,
        @NotNull(message = "Requested quantity is required")
        @Positive(message = "Requested quantity must be greater than 0")
        Integer requestedQuantity
) {}
