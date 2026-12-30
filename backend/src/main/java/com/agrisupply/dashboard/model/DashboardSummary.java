package com.agrisupply.dashboard.model;

public record DashboardSummary(
        long totalFarmers,
        long totalFertilizers,
        long totalRequests,
        long pendingRequests,
        long approvedRequests,
        long rejectedRequests,
        long lowStockFertilizers
) {}
