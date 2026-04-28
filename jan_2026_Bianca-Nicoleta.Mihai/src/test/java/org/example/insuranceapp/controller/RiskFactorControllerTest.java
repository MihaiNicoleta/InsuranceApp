package org.example.insuranceapp.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.insuranceapp.domain.enums.BuildingType;
import org.example.insuranceapp.domain.enums.RiskLevel;
import org.example.insuranceapp.error.BusinessException;
import org.example.insuranceapp.error.CustomExceptionHandler;
import org.example.insuranceapp.error.ErrorCode;
import org.example.insuranceapp.error.ErrorModel;
import org.example.insuranceapp.service.IRiskFactorConfigurationService;
import org.example.insuranceapp.web.controller.RiskFactorController;
import org.example.insuranceapp.web.dto.configuration.RiskFactorConfigurationRequestDTO;
import org.example.insuranceapp.web.dto.configuration.RiskFactorConfigurationResponseDTO;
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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Import(CustomExceptionHandler.class)
@WebMvcTest(RiskFactorController.class)
class RiskFactorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @MockitoBean
    private IRiskFactorConfigurationService riskService;

    private String createRequestBody(String level,
                                     Long referenceId,
                                     String buildingType,
                                     String adjustmentPercentage,
                                     Boolean active) throws JsonProcessingException {

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("level", level);
        body.put("referenceId", referenceId);
        body.put("buildingType", buildingType);
        body.put("adjustmentPercentage", adjustmentPercentage);
        body.put("active", active);
        return objectMapper.writeValueAsString(body);
    }

    // ================= GET LIST =================

    @Tag("get")
    @Test
    void listRiskFactors_shouldReturn200() throws Exception {
        RiskFactorConfigurationResponseDTO dto = new RiskFactorConfigurationResponseDTO(
                10L, RiskLevel.CITY, 10L, null, new BigDecimal("0.5000"), true
        );

        Page<RiskFactorConfigurationResponseDTO> page =
                new PageImpl<>(List.of(dto), PageRequest.of(0, 20), 1);

        when(riskService.listRiskFactors(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/admin/risk-factors"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].id").value(10))
                .andExpect(jsonPath("$.content[0].level").value("CITY"));

        verify(riskService).listRiskFactors(any(Pageable.class));
        verifyNoMoreInteractions(riskService);
    }

    @Tag("get")
    @Test
    void listRiskFactors_shouldRespectPageableParams() throws Exception {
        when(riskService.listRiskFactors(any(Pageable.class))).thenReturn(Page.empty());

        mockMvc.perform(get("/admin/risk-factors")
                        .param("page", "1")
                        .param("size", "5")
                        .param("sort", "id,desc"))
                .andExpect(status().isOk());

        verify(riskService).listRiskFactors(argThat(p ->
                p.getPageNumber() == 1
                        && p.getPageSize() == 5
                        && p.getSort().getOrderFor("id") != null
                        && p.getSort().getOrderFor("id").isDescending()
        ));
    }

    // ================= CREATE =================

    @Tag("create")
    @Tag("happy-path")
    @Test
    void createRiskFactor_shouldReturn201() throws Exception {
        String body = createRequestBody("CITY", 10L, null, "0.5000", true);

        RiskFactorConfigurationResponseDTO resp = new RiskFactorConfigurationResponseDTO(
                10L, RiskLevel.CITY, 10L, null, new BigDecimal("0.5000"), true
        );

        when(riskService.createRiskFactor(any(RiskFactorConfigurationRequestDTO.class))).thenReturn(resp);

        mockMvc.perform(post("/admin/risk-factors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.level").value("CITY"))
                .andExpect(jsonPath("$.referenceId").value(10))
                .andExpect(jsonPath("$.active").value(true));

        verify(riskService).createRiskFactor(any(RiskFactorConfigurationRequestDTO.class));
        verifyNoMoreInteractions(riskService);
    }

    @Tag("create")
    @Tag("validation")
    @Test
    void createRiskFactor_shouldReturn400_whenLevelNull() throws Exception {
        String body = createRequestBody(null, 10L, null, "0.5000", true);

        mockMvc.perform(post("/admin/risk-factors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].code").value("level"))
                .andExpect(jsonPath("$[0].message").exists());

        verifyNoInteractions(riskService);
    }

    @Tag("create")
    @Tag("validation")
    @Test
    void createRiskFactor_shouldReturn400_whenAdjustmentPercentageNull() throws Exception {
        // send null explicitly
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("level", "CITY");
        body.put("referenceId", 10L);
        body.put("buildingType", null);
        body.put("adjustmentPercentage", null);
        body.put("active", true);

        mockMvc.perform(post("/admin/risk-factors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].code").value("adjustmentPercentage"))
                .andExpect(jsonPath("$[0].message").exists());

        verifyNoInteractions(riskService);
    }

    @Tag("create")
    @Tag("validation")
    @Test
    void createRiskFactor_shouldReturn400_whenActiveNull() throws Exception {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("level", "CITY");
        body.put("referenceId", 10L);
        body.put("buildingType", null);
        body.put("adjustmentPercentage", "0.5000");
        body.put("active", null);

        mockMvc.perform(post("/admin/risk-factors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].code").value("active"))
                .andExpect(jsonPath("$[0].message").exists());

        verifyNoInteractions(riskService);
    }

    @Tag("create")
    @Tag("validation")
    @Test
    void createRiskFactor_shouldReturn400_whenLevelInvalidEnum() throws Exception {
        String body = createRequestBody("PLANET", 10L, null, "0.5000", true);

        mockMvc.perform(post("/admin/risk-factors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].code").value("InvalidEnumValue"))
                .andExpect(jsonPath("$[0].message").exists());

        verifyNoInteractions(riskService);
    }

    @Tag("create")
    @Test
    void createRiskFactor_shouldReturn404_whenReferenceNotFound() throws Exception {
        String body = createRequestBody("CITY", 999L, null, "0.5000", true);

        when(riskService.createRiskFactor(any(RiskFactorConfigurationRequestDTO.class)))
                .thenThrow(new BusinessException(List.of(new ErrorModel(ErrorCode.RISK_REFERENCE_NOT_FOUND))));

        mockMvc.perform(post("/admin/risk-factors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].code").value("RISK_REFERENCE_NOT_FOUND"));


        verify(riskService).createRiskFactor(any(RiskFactorConfigurationRequestDTO.class));
    }

    // ================= UPDATE =================

    @Tag("update")
    @Tag("happy-path")
    @Test
    void updateRiskFactor_shouldReturn200() throws Exception {
        String body = createRequestBody("BUILDING_TYPE", null, "RESIDENTIAL", "0.2500", true);

        RiskFactorConfigurationResponseDTO resp = new RiskFactorConfigurationResponseDTO(
                10L, RiskLevel.BUILDING_TYPE, null, BuildingType.RESIDENTIAL, new BigDecimal("0.2500"), true
        );

        when(riskService.updateRiskFactor(eq(10L), any(RiskFactorConfigurationRequestDTO.class))).thenReturn(resp);

        mockMvc.perform(put("/admin/risk-factors/{id}", 10L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.level").value("BUILDING_TYPE"))
                .andExpect(jsonPath("$.buildingType").value("RESIDENTIAL"));

        verify(riskService).updateRiskFactor(eq(10L), any(RiskFactorConfigurationRequestDTO.class));
        verifyNoMoreInteractions(riskService);
    }

    @Tag("update")
    @Tag("validation")
    @Test
    void updateRiskFactor_shouldReturn400_whenBuildingTypeInvalidEnum() throws Exception {
        String body = createRequestBody("BUILDING_TYPE", null, "CASTLE", "0.2500", true);

        mockMvc.perform(put("/admin/risk-factors/{id}", 10L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].code").value("InvalidEnumValue"))
                .andExpect(jsonPath("$[0].message").exists());

        verifyNoInteractions(riskService);
    }

    @Tag("update")
    @Test
    void updateRiskFactor_shouldReturn404_whenNotFound() throws Exception {
        String body = createRequestBody("CITY", 10L, null, "0.5000", true);

        when(riskService.updateRiskFactor(eq(999L), any(RiskFactorConfigurationRequestDTO.class)))
                .thenThrow(new BusinessException(List.of(new ErrorModel(ErrorCode.RISK_FACTOR_CONFIGURATION_NOT_FOUND))));

        mockMvc.perform(put("/admin/risk-factors/{id}", 999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$[0].code").value("RISK_FACTOR_CONFIGURATION_NOT_FOUND"));

        verify(riskService).updateRiskFactor(eq(999L), any(RiskFactorConfigurationRequestDTO.class));
    }
}
