package com.agrisupply.request.model;

import com.agrisupply.farmer.model.Farmer;
import com.agrisupply.fertilizer.model.Fertilizer;
import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "fertilizer_requests")
public class FertilizerRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long requestId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "farmer_id", nullable = false)
    private Farmer farmer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "fertilizer_id", nullable = false)
    private Fertilizer fertilizer;

    @Column(nullable = false)
    private Integer requestedQuantity;

    @Column(nullable = false)
    private OffsetDateTime requestDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RequestStatus requestStatus;

    @Column(length = 500)
    private String rejectionReason;

    @PrePersist
    public void beforeInsert() {
        if (requestDate == null) requestDate = OffsetDateTime.now();
        if (requestStatus == null) requestStatus = RequestStatus.PENDING;
    }

    public Long getRequestId() { return requestId; }
    public void setRequestId(Long requestId) { this.requestId = requestId; }
    public Farmer getFarmer() { return farmer; }
    public void setFarmer(Farmer farmer) { this.farmer = farmer; }
    public Fertilizer getFertilizer() { return fertilizer; }
    public void setFertilizer(Fertilizer fertilizer) { this.fertilizer = fertilizer; }
    public Integer getRequestedQuantity() { return requestedQuantity; }
    public void setRequestedQuantity(Integer requestedQuantity) { this.requestedQuantity = requestedQuantity; }
    public OffsetDateTime getRequestDate() { return requestDate; }
    public void setRequestDate(OffsetDateTime requestDate) { this.requestDate = requestDate; }
    public RequestStatus getRequestStatus() { return requestStatus; }
    public void setRequestStatus(RequestStatus requestStatus) { this.requestStatus = requestStatus; }
    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }
}
