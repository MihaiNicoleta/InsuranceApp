package org.example.insuranceapp.integration;

import org.example.insuranceapp.repository.client.ClientChangeHistoryRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ClientFlowsIT extends TestFlowBase {

    @Autowired
    private ClientChangeHistoryRepository clientChangeHistoryRepository;

    @Test
    void createClient_thenGet_shouldWorkEndToEnd() throws Exception {
        String req = createClientBody(
                "INDIVIDUAL",
                "Ana Ionescu",
                "9999999999999",
                "ana@example.com",
                "0722987654",
                "Str 1"
        );

        MvcResult res = mockMvc.perform(post("/brokers/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(req))
                .andExpect(status().isCreated())
                .andReturn();

        long clientId = readLongField(res, "id");
        assertTrue(clientRepository.existsById(clientId));

        mockMvc.perform(get("/brokers/clients/{id}", clientId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(clientId));
    }

    @Test
    void createClient_thenUpdate_thenGet_shouldReflectChanges() throws Exception {
        MvcResult created = mockMvc.perform(post("/brokers/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createClientBody(
                                "INDIVIDUAL", "Ana", "8888888888888",
                                "ana2@example.com", "0722000000", "Str 2")))
                .andExpect(status().isCreated())
                .andReturn();

        long clientId = readLongField(created, "id");

        mockMvc.perform(put("/brokers/clients/{id}", clientId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createClientBody(
                                "INDIVIDUAL", "Ana Updated", "8888888888888",
                                "ana.updated@example.com", "0722999999", "Str 99")))
                .andExpect(status().isOk());

        mockMvc.perform(get("/brokers/clients/{id}", clientId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Ana Updated"));
    }

    @Test
    void createClient_thenPatchIdentity_thenGet_andHistorySaved() throws Exception {
        MvcResult created = mockMvc.perform(post("/brokers/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createClientBody(
                                "INDIVIDUAL", "Mihai", "1212121212121",
                                "mihai@example.com", "0722999000", "Str 7")))
                .andExpect(status().isCreated())
                .andReturn();

        long clientId = readLongField(created, "id");

        mockMvc.perform(patch("/brokers/clients/{id}/identity", clientId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "clientType", "COMPANY",
                                "identifier", "RO44444444",
                                "reason", "Company registration"
                        )))
                        .header("X-Changed-By", "tester"))
                .andExpect(status().isOk());

        assertTrue(clientChangeHistoryRepository.existsByClientId(clientId));
    }
}
