package AgriSupply.request.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Entity
@Table(name = "fertilizer_requests")
public class FertilizerRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long requestId;

    @NotNull
    private Long farmerId;

    @NotNull
    private Long fertilizerId;

    @NotNull
    @Min(1)
    private Integer requestedQuantity;

    private LocalDateTime requestDate;

    private String requestStatus;

    private String rejectionReason;

    public FertilizerRequest() {}

    public Long getRequestId() { return requestId; }
    public void setRequestId(Long id) { this.requestId = id; }

    public Long getFarmerId() { return farmerId; }
    public void setFarmerId(Long id) { this.farmerId = id; }

    public Long getFertilizerId() { return fertilizerId; }
    public void setFertilizerId(Long id) { this.fertilizerId = id; }

    public Integer getRequestedQuantity() { return requestedQuantity; }
    public void setRequestedQuantity(Integer quantity) { this.requestedQuantity = quantity; }

    public LocalDateTime getRequestDate() { return requestDate; }
    public void setRequestDate(LocalDateTime date) { this.requestDate = date; }

    public String getRequestStatus() { return requestStatus; }
    public void setRequestStatus(String status) { this.requestStatus = status; }

    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String reason) { this.rejectionReason = reason; }
}