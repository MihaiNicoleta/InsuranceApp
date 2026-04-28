package org.example.insuranceapp.integration;

import org.example.insuranceapp.domain.geography.City;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ClientBuildingFlowsIT extends TestFlowBase {

    @Test
    void createClient_thenCreateBuilding_thenGetAndList_shouldWorkEndToEnd() throws Exception {
        City city = cityRepository.findByNameIgnoreCase("Cluj-Napoca").orElseThrow();

        // create client
        MvcResult cRes = mockMvc.perform(post("/brokers/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createClientBody(
                                "INDIVIDUAL", "Ion Popescu", "1234567890123",
                                "ion@example.com", "0722123456", "Str 1")))
                .andExpect(status().isCreated())
                .andReturn();

        long clientId = readLongField(cRes, "id");
        assertTrue(clientRepository.existsById(clientId));

        // create building
        MvcResult bRes = mockMvc.perform(post("/brokers/clients/{id}/buildings", clientId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBuildingBody(
                                city.getId(), "Strada", "12A", 2005,
                                "RESIDENTIAL", 2, 120.5, 150000,
                                List.of("FIRE_RISK"))))
                .andExpect(status().isCreated())
                .andReturn();

        long buildingId = readLongField(bRes, "id");
        assertTrue(buildingRepository.existsById(buildingId));

        // get building
        mockMvc.perform(get("/brokers/buildings/{id}", buildingId))
                .andExpect(status().isOk());

        // list buildings
        mockMvc.perform(get("/brokers/clients/{id}/buildings", clientId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1));
    }
}
