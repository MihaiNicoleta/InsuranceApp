package org.example.insuranceapp.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.insuranceapp.domain.enums.ClientType;
import org.example.insuranceapp.error.CustomExceptionHandler;
import org.example.insuranceapp.service.IClientService;
import org.example.insuranceapp.web.dto.client.ClientIdentityPatchRequestDTO;
import org.example.insuranceapp.web.dto.client.ClientRequestDTO;
import org.example.insuranceapp.web.dto.client.ClientResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import java.util.List;

import static org.example.insuranceapp.util.ClientTestDataFactory.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@WebMvcTest(controllers = org.example.insuranceapp.web.controller.ClientController.class)
@Import(CustomExceptionHandler.class)
class ClientControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IClientService clientService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private ClientRequestDTO request;
    private ClientResponseDTO responseDto;

    @BeforeEach
    void setUp() {
        request = aValidClientRequest();
        responseDto = aClientResponse(1L);
    }

    private String toJson(Object obj) throws JsonProcessingException {
        return objectMapper.writeValueAsString(obj);
    }

    // =========================================================
    // CREATE
    // =========================================================

    @Tag("create")
    @Tag("happy-path")
    @Test
    void createClient_shouldReturn201() throws Exception {
        when(clientService.createClient(any(ClientRequestDTO.class))).thenReturn(responseDto);

        mockMvc.perform(post("/brokers/clients").contentType(MediaType.APPLICATION_JSON).content(toJson(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Ion Popescu"));
    }

    @Tag("create")
    @Tag("validation")
    @Test
    void createClient_shouldReturn400_whenClientTypeIsNull() throws Exception {
        ClientRequestDTO invalid = new ClientRequestDTO(
                null, request.name(), request.identifier(), request.email(), request.phone(),
                request.addressLine()
        );

        mockMvc.perform(post("/brokers/clients").contentType(MediaType.APPLICATION_JSON).content(toJson(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].code").value("clientType"))
                .andExpect(jsonPath("$[0].message").exists());

        verifyNoInteractions(clientService);
    }

    @Tag("create")
    @Tag("validation")
    @Test
    void createClient_shouldReturn400_whenNameBlank() throws Exception {
        ClientRequestDTO invalid = new ClientRequestDTO(request.clientType(), "  ", request.identifier(), request.email(),
                request.phone(),
                request.addressLine()
        );

        mockMvc.perform(post("/brokers/clients").contentType(MediaType.APPLICATION_JSON).content(toJson(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].code").value("name"))
                .andExpect(jsonPath("$[0].message").exists());

        verifyNoInteractions(clientService);
    }

    @Tag("create")
    @Tag("validation")
    @Test
    void createClient_shouldReturn400_whenEmailInvalid() throws Exception {
        ClientRequestDTO invalid = new ClientRequestDTO(request.clientType(), request.name(), request.identifier(),
                "not-an-email",
                request.phone(),
                request.addressLine()
        );

        mockMvc.perform(post("/brokers/clients").contentType(MediaType.APPLICATION_JSON).content(toJson(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].code").value("email"))
                .andExpect(jsonPath("$[0].message").exists());

        verifyNoInteractions(clientService);
    }

    @Tag("create")
    @Tag("validation")
    @Test
    void createClient_shouldReturn400_whenPhoneBlank() throws Exception {
        ClientRequestDTO invalid = new ClientRequestDTO(request.clientType(), request.name(), request.identifier(),
                request.email(),
                "   ",
                request.addressLine()
        );

        mockMvc.perform(post("/brokers/clients").contentType(MediaType.APPLICATION_JSON).content(toJson(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].code").value("phone"))
                .andExpect(jsonPath("$[0].message").exists());

        verifyNoInteractions(clientService);
    }

    @Tag("create")
    @Tag("validation")
    @Test
    void createClient_shouldReturn400_whenClientTypeInvalidEnum() throws Exception {

        String body = """
                {
                  "clientType": "ALIEN",
                  "name": "Ion Popescu",
                  "identifier": "1234567890123",
                  "email": "ion@example.com",
                  "phone": "0722123456",
                  "addressLine": "Strada Principala 1"
                }
                """;

        mockMvc.perform(post("/brokers/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].code").value("InvalidEnumValue"))
                .andExpect(jsonPath("$[0].message").exists());

        verifyNoInteractions(clientService);
    }

    // =========================================================
    // UPDATE
    // =========================================================

    @Tag("update")
    @Tag("happy-path")
    @Test
    void updateClient_shouldReturn200() throws Exception {
        when(clientService.updateClient(eq(1L), any(ClientRequestDTO.class))).thenReturn(responseDto);

        mockMvc.perform(put("/brokers/clients/{id}", 1L).contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Ion Popescu"));
    }

    @Tag("update")
    @Tag("validation")
    @Test
    void updateClient_shouldReturn400_whenEmailInvalid() throws Exception {
        ClientRequestDTO invalid = new ClientRequestDTO(request.clientType(), request.name(), request.identifier(),
                "bad-email",
                request.phone(),
                request.addressLine()
        );

        mockMvc.perform(put("/brokers/clients/{id}", 1L).contentType(MediaType.APPLICATION_JSON).content(toJson(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].code").value("email"))
                .andExpect(jsonPath("$[0].message").exists());

        verifyNoInteractions(clientService);
    }

    @Tag("get")
    @Test
    void getClient_shouldReturn200() throws Exception {
        when(clientService.getClient(1L)).thenReturn(responseDto);

        mockMvc.perform(MockMvcRequestBuilders.get("/brokers/clients/{id}", 1L)).andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.identifier").value("1234567890123"));
    }

    @Tag("search")
    @Test
    void searchClients_shouldReturnPage() throws Exception {
        var page = new PageImpl<>(List.of(responseDto), PageRequest.of(0, 20), 1);
        when(clientService.searchClients(anyString(), anyString(), any())).thenReturn(page);

        mockMvc.perform(MockMvcRequestBuilders.get("/brokers/clients").param("name", "Ion")
                        .param("identifier", "")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].name").value("Ion Popescu"));
    }
// =========================================================
    // PATCH IDENTITY
    // =========================================================

    @Tag("patch")
    @Tag("happy-path")
    @Test
    void patchIdentity_shouldReturn200() throws Exception {
        ClientIdentityPatchRequestDTO patch = aValidIdentityPatchRequest();
        when(clientService.patchIdentity(eq(1L), any(ClientIdentityPatchRequestDTO.class), anyString()))
                .thenReturn(responseDto);

        mockMvc.perform(patch("/brokers/clients/{id}/identity", 1L).header("X-Changed-By", "tester")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(patch)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Tag("patch")
    @Tag("validation")
    @Test
    void patchIdentity_shouldReturn400_whenIdentifierBlank() throws Exception {
        ClientIdentityPatchRequestDTO invalid = new ClientIdentityPatchRequestDTO(ClientType.COMPANY, "  ",
                "some reason"
        );

        mockMvc.perform(patch("/brokers/clients/{id}/identity", 1L)
                        .header("X-Changed-By", "tester")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].code").value("identifier"))
                .andExpect(jsonPath("$[0].message").exists());

        verifyNoInteractions(clientService);
    }

    @Tag("patch")
    @Tag("validation")
    @Test
    void patchIdentity_shouldReturn400_whenReasonBlank() throws Exception {
        ClientIdentityPatchRequestDTO invalid = new ClientIdentityPatchRequestDTO(ClientType.COMPANY, "RO987654321", "   ");

        mockMvc.perform(patch("/brokers/clients/{id}/identity", 1L).header("X-Changed-By", "tester")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].code").value("reason"))
                .andExpect(jsonPath("$[0].message").exists());

        verifyNoInteractions(clientService);
    }

    @Tag("patch")
    @Tag("validation")
    @Test
    void patchIdentity_shouldReturn400_whenClientTypeInvalidEnum() throws Exception {
        String body = """
                {
                  "clientType": "ALIEN",
                  "identifier": "RO987654321",
                  "reason": "some reason"
                }
                """;

        mockMvc.perform(patch("/brokers/clients/{id}/identity", 1L)
                        .header("X-Changed-By", "tester")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].code").value("InvalidEnumValue"))
                .andExpect(jsonPath("$[0].message").exists());

        verifyNoInteractions(clientService);
    }
}
