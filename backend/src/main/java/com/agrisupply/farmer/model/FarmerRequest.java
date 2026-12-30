package com.agrisupply.farmer.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record FarmerRequest(
        @NotBlank(message = "Farmer name is required") String farmerName,
        @NotBlank(message = "Phone number is required")
        @Pattern(regexp = "^[0-9]{10}$", message = "Phone number must contain exactly 10 digits")
        String phoneNumber,
        @NotBlank(message = "Address is required") String address,
        @NotBlank(message = "Village is required") String village
) {}
