package org.example.insuranceapp.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.insuranceapp.domain.enums.BrokerStatus;
import org.example.insuranceapp.error.BusinessException;
import org.example.insuranceapp.error.CustomExceptionHandler;
import org.example.insuranceapp.error.ErrorCode;
import org.example.insuranceapp.error.ErrorModel;
import org.example.insuranceapp.service.IBrokerService;
import org.example.insuranceapp.web.controller.BrokerController;
import org.example.insuranceapp.web.dto.broker.BrokerRequestDTO;
import org.example.insuranceapp.web.dto.broker.BrokerResponseDTO;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.*;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Import(CustomExceptionHandler.class)
@WebMvcTest(BrokerController.class)
class BrokerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @MockitoBean
    private IBrokerService brokerService;

    private String createBody(String brokerCode, String name, String email, String phone, String status, String commission) throws Exception {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("brokerCode", brokerCode);
        body.put("name", name);
        body.put("email", email);
        body.put("phone", phone);
        body.put("status", status);
        body.put("commissionPercentage", commission);
        return objectMapper.writeValueAsString(body);
    }

    private BrokerResponseDTO sampleBroker(Long id, BrokerStatus status) {
        return new BrokerResponseDTO(
                id,
                "BRK-1",
                "Broker One",
                "broker@example.com",
                "0700000000",
                status,
                new BigDecimal("1.5000"),
                Instant.now(),
                Instant.now()
        );
    }

    // ================= LIST =================

    @Tag("get")
    @Test
    void listBrokers_shouldReturn200() throws Exception {
        Page<BrokerResponseDTO> page = new PageImpl<>(List.of(sampleBroker(1L, BrokerStatus.ACTIVE)),
                PageRequest.of(0, 20), 1);

        when(brokerService.listBrokers(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/admin/brokers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].brokerCode").value("BRK-1"));

        verify(brokerService).listBrokers(any(Pageable.class));
        verifyNoMoreInteractions(brokerService);
    }

    // ================= GET =================

    @Tag("get")
    @Test
    void getBroker_shouldReturn200() throws Exception {
        when(brokerService.getBroker(1L)).thenReturn(sampleBroker(1L, BrokerStatus.ACTIVE));

        mockMvc.perform(get("/admin/brokers/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        verify(brokerService).getBroker(1L);
        verifyNoMoreInteractions(brokerService);
    }

    @Tag("get")
    @Test
    void getBroker_shouldReturn404_whenNotFound() throws Exception {
        when(brokerService.getBroker(999L))
                .thenThrow(new BusinessException(List.of(new ErrorModel(ErrorCode.BROKER_NOT_FOUND))));

        mockMvc.perform(get("/admin/brokers/{id}", 999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$[0].code").value("BROKER_NOT_FOUND"));

        verify(brokerService).getBroker(999L);
    }

    // ================= CREATE =================

    @Tag("create")
    @Tag("happy-path")
    @Test
    void createBroker_shouldReturn201() throws Exception {
        String body = createBody("brk-1", "Broker One", "broker@example.com", "0700000000", "ACTIVE", "1.5000");
        when(brokerService.createBroker(any(BrokerRequestDTO.class))).thenReturn(sampleBroker(1L, BrokerStatus.ACTIVE));

        mockMvc.perform(post("/admin/brokers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1));

        verify(brokerService).createBroker(any(BrokerRequestDTO.class));
        verifyNoMoreInteractions(brokerService);
    }

    @Tag("create")
    @Tag("validation")
    @Test
    void createBroker_shouldReturn400_whenEmailInvalid() throws Exception {
        String body = createBody("brk-1", "Broker One", "bad-email", "0700000000", "ACTIVE", "1.5000");

        mockMvc.perform(post("/admin/brokers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].code").value("email"))
                .andExpect(jsonPath("$[0].message").exists());

        verifyNoInteractions(brokerService);
    }

    @Tag("create")
    @Tag("validation")
    @Test
    void createBroker_shouldReturn400_whenStatusInvalidEnum() throws Exception {
        String body = createBody("brk-1", "Broker One", "broker@example.com", "0700000000", "ENABLED", "1.5000");

        mockMvc.perform(post("/admin/brokers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].code").value("InvalidEnumValue"))
                .andExpect(jsonPath("$[0].message").exists());

        verifyNoInteractions(brokerService);
    }

    // ================= UPDATE =================

    @Tag("update")
    @Tag("happy-path")
    @Test
    void updateBroker_shouldReturn200() throws Exception {
        String body = createBody("brk-1", "Broker One", "broker@example.com", "0700000000", "ACTIVE", "1.5000");
        when(brokerService.updateBroker(eq(1L), any(BrokerRequestDTO.class))).thenReturn(sampleBroker(1L, BrokerStatus.ACTIVE));

        mockMvc.perform(put("/admin/brokers/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());

        verify(brokerService).updateBroker(eq(1L), any(BrokerRequestDTO.class));
        verifyNoMoreInteractions(brokerService);
    }

    // ================= ACTIVATE / DEACTIVATE =================

    @Tag("update")
    @Test
    void activateBroker_shouldReturn200() throws Exception {
        when(brokerService.activateBroker(1L)).thenReturn(sampleBroker(1L, BrokerStatus.ACTIVE));

        mockMvc.perform(post("/admin/brokers/{id}/activate", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        verify(brokerService).activateBroker(1L);
        verifyNoMoreInteractions(brokerService);
    }

    @Tag("update")
    @Test
    void deactivateBroker_shouldReturn200() throws Exception {
        when(brokerService.deactivateBroker(1L)).thenReturn(sampleBroker(1L, BrokerStatus.INACTIVE));

        mockMvc.perform(post("/admin/brokers/{id}/deactivate", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("INACTIVE"));

        verify(brokerService).deactivateBroker(1L);
        verifyNoMoreInteractions(brokerService);
    }
}
