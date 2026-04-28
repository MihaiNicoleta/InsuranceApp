package org.example.insuranceapp.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.insuranceapp.domain.enums.PolicyStatus;
import org.example.insuranceapp.error.BusinessException;
import org.example.insuranceapp.error.CustomExceptionHandler;
import org.example.insuranceapp.error.ErrorCode;
import org.example.insuranceapp.error.ErrorModel;
import org.example.insuranceapp.service.IPolicyService;
import org.example.insuranceapp.web.controller.PolicyController;
import org.example.insuranceapp.web.dto.policy.*;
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
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Import(CustomExceptionHandler.class)
@WebMvcTest(PolicyController.class)
class PolicyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @MockitoBean
    private IPolicyService policyService;

    private String createDraftBody(Long clientId, Long buildingId, Long brokerId, Long currencyId,
                                   String basePremium, String startDate, String endDate) throws Exception {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("clientId", clientId);
        body.put("buildingId", buildingId);
        body.put("brokerId", brokerId);
        body.put("currencyId", currencyId);
        body.put("basePremium", basePremium);
        body.put("startDate", startDate);
        body.put("endDate", endDate);
        return objectMapper.writeValueAsString(body);
    }

    private String cancelBody(String reason, String cancellationDate) throws Exception {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("reason", reason);
        body.put("cancellationDate", cancellationDate);
        return objectMapper.writeValueAsString(body);
    }

    // ================= LIST =================

    @Tag("get")
    @Test
    void listPolicies_shouldReturn200() throws Exception {
        PolicyResponseDTO dto = new PolicyResponseDTO(
                10L, "POL-AAAA1111", PolicyStatus.DRAFT,
                1L, 10L, 2L, 1L,
                new BigDecimal("100.00"), new BigDecimal("120.00"),
                LocalDate.of(2026, 2, 10), LocalDate.of(2026, 3, 10)
        );

        Page<PolicyResponseDTO> page = new PageImpl<>(List.of(dto), PageRequest.of(0, 20), 1);
        when(policyService.listPolicies(any(), any(), any(), any(), any(), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/brokers/policies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].policyNumber").value("POL-AAAA1111"));

        verify(policyService).listPolicies(any(), any(), any(), any(), any(), any(Pageable.class));
        verifyNoMoreInteractions(policyService);
    }

    @Tag("get")
    @Test
    void listPolicies_shouldRespectPageableParams() throws Exception {
        when(policyService.listPolicies(any(), any(), any(), any(), any(), any(Pageable.class))).thenReturn(Page.empty());

        mockMvc.perform(get("/brokers/policies")
                        .param("page", "2")
                        .param("size", "5")
                        .param("sort", "id,desc"))
                .andExpect(status().isOk());

        verify(policyService).listPolicies(any(), any(), any(), any(), any(), argThat(p ->
                p.getPageNumber() == 2
                        && p.getPageSize() == 5
                        && p.getSort().getOrderFor("id") != null
                        && p.getSort().getOrderFor("id").isDescending()
        ));
    }

    // ================= DETAILS =================

    @Tag("get")
    @Test
    void getPolicyDetails_shouldReturn200() throws Exception {
        PolicyDetailsResponseDTO details = new PolicyDetailsResponseDTO(
                10L, "POL-AAAA1111", PolicyStatus.DRAFT,
                1L, "Ion",
                2L, "BRK-1", "Broker",
                10L, "Str", "12A", "RESIDENTIAL",
                10L, "Cluj", 5L, "Cluj", 1L, "Romania",
                1L, "RON",
                new BigDecimal("100.00"), new BigDecimal("120.00"),
                LocalDate.of(2026, 2, 10), LocalDate.of(2026, 3, 10),
                null, null,
                List.of()
        );

        when(policyService.getPolicyDetails(10L)).thenReturn(details);

        mockMvc.perform(get("/brokers/policies/{id}", 10L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.policyNumber").value("POL-AAAA1111"))
                .andExpect(jsonPath("$.clientName").value("Ion"));

        verify(policyService).getPolicyDetails(10L);
        verifyNoMoreInteractions(policyService);
    }

    @Tag("get")
    @Test
    void getPolicyDetails_shouldReturn404_whenNotFound() throws Exception {
        when(policyService.getPolicyDetails(999L))
                .thenThrow(new BusinessException(List.of(new ErrorModel(ErrorCode.POLICY_NOT_FOUND))));

        mockMvc.perform(get("/brokers/policies/{id}", 999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$[0].code").value("POLICY_NOT_FOUND"));

        verify(policyService).getPolicyDetails(999L);
    }

    // ================= CREATE DRAFT =================

    @Tag("create")
    @Tag("happy-path")
    @Test
    void createDraft_shouldReturn201() throws Exception {
        String body = createDraftBody(1L, 10L, 2L, 1L, "100.00", "2026-02-10", "2026-03-10");

        PolicyResponseDTO resp = new PolicyResponseDTO(
                10L, "POL-AAAA1111", PolicyStatus.DRAFT,
                1L, 10L, 2L, 1L,
                new BigDecimal("100.00"), new BigDecimal("120.00"),
                LocalDate.of(2026, 2, 10), LocalDate.of(2026, 3, 10)
        );

        when(policyService.createDraftPolicy(any(PolicyCreateRequestDTO.class))).thenReturn(resp);

        mockMvc.perform(post("/brokers/policies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("DRAFT"))
                .andExpect(jsonPath("$.id").value(10));

        verify(policyService).createDraftPolicy(any(PolicyCreateRequestDTO.class));
        verifyNoMoreInteractions(policyService);
    }

    @Tag("create")
    @Tag("validation")
    @Test
    void createDraft_shouldReturn400_whenClientIdNull() throws Exception {
        String body = createDraftBody(null, 10L, 2L, 1L, "100.00", "2026-02-10", "2026-03-10");

        mockMvc.perform(post("/brokers/policies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].code").value("clientId"))
                .andExpect(jsonPath("$[0].message").exists());

        verifyNoInteractions(policyService);
    }

    // ================= ACTIVATE =================

    @Tag("update")
    @Test
    void activate_shouldReturn200() throws Exception {
        PolicyResponseDTO resp = new PolicyResponseDTO(
                10L, "POL-AAAA1111", PolicyStatus.ACTIVE,
                1L, 10L, 2L, 1L,
                new BigDecimal("100.00"), new BigDecimal("125.00"),
                LocalDate.of(2026, 2, 10), LocalDate.of(2026, 3, 10)
        );

        when(policyService.activatePolicy(10L)).thenReturn(resp);

        mockMvc.perform(post("/brokers/policies/{id}/activate", 10L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        verify(policyService).activatePolicy(10L);
        verifyNoMoreInteractions(policyService);
    }

    // ================= CANCEL =================

    @Tag("update")
    @Test
    void cancel_shouldReturn200() throws Exception {
        String body = cancelBody("client request", "2026-02-15");

        PolicyResponseDTO resp = new PolicyResponseDTO(
                10L, "POL-AAAA1111", PolicyStatus.CANCELLED,
                1L, 10L, 2L, 1L,
                new BigDecimal("100.00"), new BigDecimal("120.00"),
                LocalDate.of(2026, 2, 10), LocalDate.of(2026, 3, 10)
        );

        when(policyService.cancelPolicy(eq(10L), any(PolicyCancelRequestDTO.class))).thenReturn(resp);

        mockMvc.perform(post("/brokers/policies/{id}/cancel", 10L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        verify(policyService).cancelPolicy(eq(10L), any(PolicyCancelRequestDTO.class));
        verifyNoMoreInteractions(policyService);
    }

    @Tag("update")
    @Tag("validation")
    @Test
    void cancel_shouldReturn400_whenReasonBlank() throws Exception {
        String body = cancelBody("   ", "2026-02-15");

        mockMvc.perform(post("/brokers/policies/{id}/cancel", 10L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].code").value("reason"))
                .andExpect(jsonPath("$[0].message").exists());

        verifyNoInteractions(policyService);
    }

    @Tag("update")
    @Test
    void cancel_shouldReturn404_whenPolicyNotFound() throws Exception {
        String body = cancelBody("client request", "2026-02-15");

        when(policyService.cancelPolicy(eq(999L), any(PolicyCancelRequestDTO.class)))
                .thenThrow(new BusinessException(List.of(new ErrorModel(ErrorCode.POLICY_NOT_FOUND))));

        mockMvc.perform(post("/brokers/policies/{id}/cancel", 999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$[0].code").value("POLICY_NOT_FOUND"));

        verify(policyService).cancelPolicy(eq(999L), any(PolicyCancelRequestDTO.class));
    }
}
