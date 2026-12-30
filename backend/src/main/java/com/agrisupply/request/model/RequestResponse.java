package com.agrisupply.request.model;

import java.time.OffsetDateTime;

public record RequestResponse(
        Long requestId,
        Long farmerId,
        Long fertilizerId,
        Integer requestedQuantity,
        OffsetDateTime requestDate,
        String requestStatus,
        String rejectionReason
) {
    public static RequestResponse from(FertilizerRequest request) {
        return new RequestResponse(
                request.getRequestId(),
                request.getFarmer().getFarmerId(),
                request.getFertilizer().getFertilizerId(),
                request.getRequestedQuantity(),
                request.getRequestDate(),
                request.getRequestStatus().name(),
                request.getRejectionReason()
        );
    }
}
