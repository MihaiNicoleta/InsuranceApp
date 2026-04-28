package org.example.insuranceapp.integration;

import org.example.insuranceapp.domain.geography.City;
import org.example.insuranceapp.repository.policy.PolicyRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import jakarta.persistence.EntityManager;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class PolicyFullFlowIT extends TestFlowBase {

    @Autowired
    private PolicyRepository policyRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void createClient_thenBuilding_thenDraftPolicy_thenActivate_shouldWorkEndToEnd() throws Exception {
        City city = cityRepository.findByNameIgnoreCase("Cluj-Napoca").orElseThrow();

        // 1) create broker
        MvcResult brokerRes = mockMvc.perform(post("/admin/brokers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBrokerBody(
                                "BR-FLOW-1",
                                "Broker Flow 1",
                                "broker.flow1@example.com",
                                "0711111111",
                                "ACTIVE",
                                10.0000
                        )))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andReturn();
        long brokerId = readLongField(brokerRes, "id");

        // 2) create currency
        MvcResult currencyRes = mockMvc.perform(post("/admin/currencies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createCurrencyBody(
                                "XAE",
                                "Test Currency XAE",
                                1.000000,
                                true
                        )))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.code").value("XAE"))
                .andExpect(jsonPath("$.isActive").value(true))
                .andReturn();
        long currencyId = readLongField(currencyRes, "id");

        // 3) create client (broker)
        MvcResult clientRes = mockMvc.perform(post("/brokers/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createClientBody(
                                "INDIVIDUAL",
                                "Policy Flow Client",
                                "1111111111111",
                                "pflow.client@example.com",
                                "0722000001",
                                "Str Test 1"
                        )))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andReturn();
        long clientId = readLongField(clientRes, "id");
        assertTrue(clientRepository.existsById(clientId));

        // 4) create building
        MvcResult buildingRes = mockMvc.perform(post("/brokers/clients/{id}/buildings", clientId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBuildingBody(
                                city.getId(),
                                "Strada Policy",
                                "10A",
                                2008,
                                "RESIDENTIAL",
                                2,
                                120.5,
                                150000,
                                List.of("FIRE_RISK")
                        )))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andReturn();
        long buildingId = readLongField(buildingRes, "id");
        assertTrue(buildingRepository.existsById(buildingId));

        // 5) create draft policy
        MvcResult draftRes = mockMvc.perform(post("/brokers/policies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createPolicyBody(
                                clientId,
                                buildingId,
                                brokerId,
                                currencyId,
                                100.00,
                                "2026-04-10",
                                "2026-06-10"
                        )))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.status").value("DRAFT"))
                .andReturn();

        long policyId = readLongField(draftRes, "id");
        assertTrue(policyRepository.existsById(policyId));

        entityManager.clear();

        // 6) activate policy
        mockMvc.perform(post("/brokers/policies/{policyId}/activate", policyId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(policyId))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.finalPremium").exists());

        // 7) details endpoint
        mockMvc.perform(get("/brokers/policies/{policyId}", policyId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(policyId))
                .andExpect(jsonPath("$.clientId").value(clientId))
                .andExpect(jsonPath("$.buildingId").value(buildingId))
                .andExpect(jsonPath("$.brokerId").value(brokerId))
                .andExpect(jsonPath("$.currencyId").value(currencyId))
                .andExpect(jsonPath("$.policyNumber").exists());
    }
}
