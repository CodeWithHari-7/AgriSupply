package com.agrisupply.request.model;

import jakarta.validation.constraints.NotBlank;

public record RejectRequest(
        @NotBlank(message = "Rejection reason is required") String rejectionReason
) {}
