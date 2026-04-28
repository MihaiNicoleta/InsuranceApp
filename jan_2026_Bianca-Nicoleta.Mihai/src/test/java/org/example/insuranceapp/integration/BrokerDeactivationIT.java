package org.example.insuranceapp.integration;

import org.example.insuranceapp.domain.geography.City;
import org.example.insuranceapp.repository.policy.PolicyRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class BrokerDeactivationIT extends TestFlowBase {

    @Autowired
    private PolicyRepository policyRepository;

    @Test
    void deactivateBroker_shouldBlockNewPolicies_butExistingPoliciesRemain() throws Exception {
        City city = cityRepository.findByNameIgnoreCase("Cluj-Napoca").orElseThrow();

        MvcResult brokerRes = mockMvc.perform(post("/admin/brokers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBrokerBody(
                                "BR-DEACT-1",
                                "Broker Deact",
                                "deact@example.com",
                                "0711113333",
                                "ACTIVE",
                                10.0000
                        )))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andReturn();

        long brokerId = readLongField(brokerRes, "id");

        long currencyId = readLongField(
                mockMvc.perform(post("/admin/currencies")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(createCurrencyBody("XAA", "Test Currency XAA", 1.000000, true)))
                        .andExpect(status().isCreated())
                        .andReturn(),
                "id"
        );

        // client + building
        long clientId = readLongField(
                mockMvc.perform(post("/brokers/clients")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(createClientBody(
                                        "INDIVIDUAL",
                                        "Broker Deact Client",
                                        "5555555555555",
                                        "bdc@example.com",
                                        "0722000005",
                                        "Str"
                                )))
                        .andExpect(status().isCreated())
                        .andReturn(),
                "id"
        );

        long buildingId = readLongField(
                mockMvc.perform(post("/brokers/clients/{id}/buildings", clientId)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(createBuildingBody(
                                        city.getId(),
                                        "Str",
                                        "3",
                                        2002,
                                        "RESIDENTIAL",
                                        1,
                                        80,
                                        100000,
                                        List.of("FIRE_RISK")
                                )))
                        .andExpect(status().isCreated())
                        .andReturn(),
                "id"
        );

        // create first policy (should succeed)
        long before = policyRepository.count();

        MvcResult p1Res = mockMvc.perform(post("/brokers/policies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createPolicyBody(
                                clientId,
                                buildingId,
                                brokerId,
                                currencyId,
                                100.00,
                                "2026-02-10",
                                "2026-03-10"
                        )))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("DRAFT"))
                .andReturn();

        long policy1Id = readLongField(p1Res, "id");
        assertTrue(policyRepository.existsById(policy1Id));
        assertEquals(before + 1, policyRepository.count());

        // deactivate broker
        mockMvc.perform(post("/admin/brokers/{id}/deactivate", brokerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(brokerId))
                .andExpect(jsonPath("$.status").value("INACTIVE"));

        // creating a new policy with inactive broker should fail -> app  returns 400
        mockMvc.perform(post("/brokers/policies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createPolicyBody(
                                clientId,
                                buildingId,
                                brokerId,
                                currencyId,
                                120.00,
                                "2026-02-11",
                                "2026-03-11"
                        )))
                .andExpect(status().isBadRequest());

        // existing policy remains accessible
        mockMvc.perform(get("/brokers/policies/{policyId}", policy1Id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(policy1Id));
    }
}
