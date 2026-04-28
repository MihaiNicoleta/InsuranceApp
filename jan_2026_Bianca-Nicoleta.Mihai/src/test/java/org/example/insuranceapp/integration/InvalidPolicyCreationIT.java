package org.example.insuranceapp.integration;

import org.example.insuranceapp.domain.geography.City;
import org.example.insuranceapp.repository.policy.PolicyRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class InvalidPolicyCreationIT extends TestFlowBase {

    @Autowired
    private PolicyRepository policyRepository;

    @Test
    void createPolicy_shouldReturn404_whenClientDoesNotExist() throws Exception {
        City city = cityRepository.findByNameIgnoreCase("Cluj-Napoca").orElseThrow();

        long brokerId = readLongField(
                mockMvc.perform(post("/admin/brokers")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(createBrokerBody(
                                        "BR-INV-1",
                                        "Broker Inv 1",
                                        "broker.inv1@example.com",
                                        "0711112221",
                                        "ACTIVE",
                                        10.0000
                                )))
                        .andExpect(status().isCreated())
                        .andReturn(),
                "id"
        );

        long currencyId = readLongField(
                mockMvc.perform(post("/admin/currencies")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(createCurrencyBody(
                                        "XAB",
                                        "Test Currency XAB",
                                        4.900000,
                                        true
                                )))
                        .andExpect(status().isCreated())
                        .andReturn(),
                "id"
        );

        // create a real client+building, but use wrong clientId in policy request
        long realClientId = readLongField(
                mockMvc.perform(post("/brokers/clients")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(createClientBody(
                                        "INDIVIDUAL",
                                        "Real Client",
                                        "2222222222222",
                                        "real.client@example.com",
                                        "0722000002",
                                        "Str"
                                )))
                        .andExpect(status().isCreated())
                        .andReturn(),
                "id"
        );

        long buildingId = readLongField(
                mockMvc.perform(post("/brokers/clients/{id}/buildings", realClientId)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(createBuildingBody(
                                        city.getId(),
                                        "Str",
                                        "1",
                                        2000,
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

        long before = policyRepository.count();

        mockMvc.perform(post("/brokers/policies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createPolicyBody(
                                999999L, // non-existent client
                                buildingId,
                                brokerId,
                                currencyId,
                                100.00,
                                "2026-02-10",
                                "2026-03-10"
                        )))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].code").value("CLIENT_NOT_FOUND"))
                .andExpect(jsonPath("$[0].message").value("Client not found"));

        assertEquals(before, policyRepository.count());
    }

    @Test
    void createPolicy_shouldReturn404_whenBuildingDoesNotExist() throws Exception {
        long brokerId = readLongField(
                mockMvc.perform(post("/admin/brokers")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(createBrokerBody(
                                        "BR-INV-2",
                                        "Broker Inv 2",
                                        "broker.inv2@example.com",
                                        "0711112222",
                                        "ACTIVE",
                                        10.0000
                                )))
                        .andExpect(status().isCreated())
                        .andReturn(),
                "id"
        );

        long currencyId = readLongField(
                mockMvc.perform(post("/admin/currencies")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(createCurrencyBody(
                                        "XAC",
                                        "Test Currency XAC",
                                        4.500000,
                                        true
                                )))
                        .andExpect(status().isCreated())
                        .andReturn(),
                "id"
        );

        long clientId = readLongField(
                mockMvc.perform(post("/brokers/clients")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(createClientBody(
                                        "INDIVIDUAL",
                                        "Client For Bad Building",
                                        "3333333333333",
                                        "cb@example.com",
                                        "0722000003",
                                        "Str"
                                )))
                        .andExpect(status().isCreated())
                        .andReturn(),
                "id"
        );

        long before = policyRepository.count();

        mockMvc.perform(post("/brokers/policies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createPolicyBody(
                                clientId,
                                999999L, // non-existent building
                                brokerId,
                                currencyId,
                                100.00,
                                "2026-02-10",
                                "2026-03-10"
                        )))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].code").value("BUILDING_NOT_FOUND"))
                .andExpect(jsonPath("$[0].message").value("Building not found"));

        assertEquals(before, policyRepository.count());
    }

    @Test
    void createPolicy_shouldReturn400_whenBasePremiumNegative() throws Exception {
        City city = cityRepository.findByNameIgnoreCase("Cluj-Napoca").orElseThrow();

        long brokerId = readLongField(
                mockMvc.perform(post("/admin/brokers")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(createBrokerBody(
                                        "BR-INV-3",
                                        "Broker Inv 3",
                                        "broker.inv3@example.com",
                                        "0711112223",
                                        "ACTIVE",
                                        10.0000
                                )))
                        .andExpect(status().isCreated())
                        .andReturn(),
                "id"
        );

        long currencyId = readLongField(
                mockMvc.perform(post("/admin/currencies")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(createCurrencyBody(
                                        "XAD",
                                        "Test Currency XAD",
                                        5.700000,
                                        true
                                )))
                        .andExpect(status().isCreated())
                        .andReturn(),
                "id"
        );

        long clientId = readLongField(
                mockMvc.perform(post("/brokers/clients")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(createClientBody(
                                        "INDIVIDUAL",
                                        "Neg Premium Client",
                                        "4444444444444",
                                        "neg@example.com",
                                        "0722000004",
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
                                        "2",
                                        2001,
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

        long before = policyRepository.count();

        mockMvc.perform(post("/brokers/policies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createPolicyBody(
                                clientId,
                                buildingId,
                                brokerId,
                                currencyId,
                                -10.00,
                                "2026-02-10",
                                "2026-03-10"
                        )))
                .andExpect(status().isBadRequest());

        assertEquals(before, policyRepository.count());
    }
}
