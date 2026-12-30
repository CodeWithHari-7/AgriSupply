package com.agrisupply;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_CLASS)
class AgriSupplyIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private JsonNode data(MvcResult result) throws Exception {
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("data");
    }

    @Test
    void fullWorkflowAndErrorCases() throws Exception {
        // Health
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value("UP"));

        // 1. Register farmer
        MvcResult farmerResult = mockMvc.perform(post("/api/farmers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"farmerName":"Arun Kumar","phoneNumber":"9123456780",
                                 "address":"Gandhi Street","village":"Coimbatore"}"""))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andReturn();
        long farmerId = data(farmerResult).get("farmerId").asLong();

        // Duplicate phone -> 409, invalid phone -> 400
        mockMvc.perform(post("/api/farmers").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"farmerName":"Copy","phoneNumber":"9123456780",
                                 "address":"X","village":"Y"}"""))
                .andExpect(status().isConflict());
        mockMvc.perform(post("/api/farmers").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"farmerName":"Bad","phoneNumber":"123",
                                 "address":"X","village":"Y"}"""))
                .andExpect(status().isBadRequest());

        // 2-3. View + update farmer
        mockMvc.perform(get("/api/farmers/" + farmerId)).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.farmerName").value("Arun Kumar"));
        mockMvc.perform(put("/api/farmers/" + farmerId).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"farmerName":"Arun Kumar","phoneNumber":"9123456780",
                                 "address":"Gandhi Street","village":"Pollachi"}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.village").value("Pollachi"));
        mockMvc.perform(get("/api/farmers/999999")).andExpect(status().isNotFound());

        // 4-5. Add fertilizer + view availability
        MvcResult fertilizerResult = mockMvc.perform(post("/api/fertilizers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fertilizerName":"Urea","fertilizerType":"Nitrogen","price":300,
                                 "availableQuantity":15,"minimumStockLevel":10}"""))
                .andExpect(status().isCreated()).andReturn();
        long fertilizerId = data(fertilizerResult).get("fertilizerId").asLong();
        mockMvc.perform(get("/api/fertilizers")).andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].availableQuantity").value(15));

        // Missing farmer / fertilizer on request -> 404
        mockMvc.perform(post("/api/requests").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"farmerId\":999999,\"fertilizerId\":" + fertilizerId
                                + ",\"requestedQuantity\":1}"))
                .andExpect(status().isNotFound());
        mockMvc.perform(post("/api/requests").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"farmerId\":" + farmerId
                                + ",\"fertilizerId\":999999,\"requestedQuantity\":1}"))
                .andExpect(status().isNotFound());

        // 6-8. Create request, approve, stock 15 -> 10
        MvcResult requestResult = mockMvc.perform(post("/api/requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"farmerId\":" + farmerId + ",\"fertilizerId\":" + fertilizerId
                                + ",\"requestedQuantity\":5}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.requestStatus").value("PENDING")).andReturn();
        long requestId = data(requestResult).get("requestId").asLong();

        mockMvc.perform(put("/api/requests/" + requestId + "/approve"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.requestStatus").value("APPROVED"));
        mockMvc.perform(get("/api/fertilizers/" + fertilizerId))
                .andExpect(jsonPath("$.data.availableQuantity").value(10));

        // Repeated approval -> 409 and stock unchanged
        mockMvc.perform(put("/api/requests/" + requestId + "/approve"))
                .andExpect(status().isConflict());
        mockMvc.perform(get("/api/fertilizers/" + fertilizerId))
                .andExpect(jsonPath("$.data.availableQuantity").value(10));

        // Low stock: 10 <= minimum 10
        mockMvc.perform(get("/api/fertilizers/low-stock")).andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1));

        // Insufficient stock approval -> 409
        MvcResult bigResult = mockMvc.perform(post("/api/requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"farmerId\":" + farmerId + ",\"fertilizerId\":" + fertilizerId
                                + ",\"requestedQuantity\":50}"))
                .andExpect(status().isCreated()).andReturn();
        long bigRequestId = data(bigResult).get("requestId").asLong();
        mockMvc.perform(put("/api/requests/" + bigRequestId + "/approve"))
                .andExpect(status().isConflict());

        // 9. Reject with reason; blank reason -> 400
        mockMvc.perform(put("/api/requests/" + bigRequestId + "/reject")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"rejectionReason\":\"\"}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(put("/api/requests/" + bigRequestId + "/reject")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"rejectionReason\":\"Insufficient stock\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.requestStatus").value("REJECTED"))
                .andExpect(jsonPath("$.data.rejectionReason").value("Insufficient stock"));

        // 10. Dashboard counts
        MvcResult dashboard = mockMvc.perform(get("/api/dashboard/summary"))
                .andExpect(status().isOk()).andReturn();
        JsonNode summary = data(dashboard);
        assertThat(summary.get("totalFarmers").asLong()).isEqualTo(1);
        assertThat(summary.get("totalFertilizers").asLong()).isEqualTo(1);
        assertThat(summary.get("totalRequests").asLong()).isEqualTo(2);
        assertThat(summary.get("pendingRequests").asLong()).isEqualTo(0);
        assertThat(summary.get("approvedRequests").asLong()).isEqualTo(1);
        assertThat(summary.get("rejectedRequests").asLong()).isEqualTo(1);
        assertThat(summary.get("lowStockFertilizers").asLong()).isEqualTo(1);
    }
}
