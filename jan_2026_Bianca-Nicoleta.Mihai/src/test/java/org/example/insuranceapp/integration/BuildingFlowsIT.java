package org.example.insuranceapp.integration;

import org.example.insuranceapp.domain.geography.City;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class BuildingFlowsIT extends TestFlowBase {

    @Test
    void createClient_thenCreateBuilding_thenUpdateBuilding_thenGet_shouldReflectChanges() throws Exception {
        City city = cityRepository.findByNameIgnoreCase("Cluj-Napoca").orElseThrow();

        MvcResult cRes = mockMvc.perform(post("/brokers/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createClientBody(
                                "INDIVIDUAL", "Ion", "7777777777777",
                                "ion7@example.com", "0722000777", "Str 7")))
                .andExpect(status().isCreated())
                .andReturn();

        long clientId = readLongField(cRes, "id");

        MvcResult bRes = mockMvc.perform(post("/brokers/clients/{id}/buildings", clientId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBuildingBody(
                                city.getId(), "Str", "1", 2000,
                                "RESIDENTIAL", 1, 80, 100000,
                                List.of("FIRE_RISK"))))
                .andExpect(status().isCreated())
                .andReturn();

        long buildingId = readLongField(bRes, "id");
        assertTrue(buildingRepository.existsById(buildingId)); // verify if the building is saved

        mockMvc.perform(put("/brokers/buildings/{id}", buildingId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBuildingBody(
                                city.getId(), "Str Updated", "99B", 2010,
                                "COMMERCIAL", 5, 250, 300000,
                                List.of("EARTHQUAKE_ZONE"))))
                .andExpect(status().isOk());

        mockMvc.perform(get("/brokers/buildings/{id}", buildingId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.buildingType").value("COMMERCIAL"));
    }
}
