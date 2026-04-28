package org.example.insuranceapp.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.insuranceapp.domain.enums.FeeType;
import org.example.insuranceapp.error.BusinessException;
import org.example.insuranceapp.error.CustomExceptionHandler;
import org.example.insuranceapp.error.ErrorCode;
import org.example.insuranceapp.error.ErrorModel;
import org.example.insuranceapp.service.IFeeConfigurationService;
import org.example.insuranceapp.web.controller.FeeController;
import org.example.insuranceapp.web.dto.configuration.FeeConfigurationRequestDTO;
import org.example.insuranceapp.web.dto.configuration.FeeConfigurationResponseDTO;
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
@WebMvcTest(FeeController.class)
class FeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @MockitoBean
    private IFeeConfigurationService feeService;

    private String createBody(String name, String type, String percentage,
                              String effectiveFrom, String effectiveTo, Boolean active) throws Exception {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("name", name);
        body.put("type", type);
        body.put("percentage", percentage);
        body.put("effectiveFrom", effectiveFrom);
        body.put("effectiveTo", effectiveTo);
        body.put("active", active);
        return objectMapper.writeValueAsString(body);
    }

    // ================= GET LIST =================

    @Tag("get")
    @Test
    void listFees_shouldReturn200() throws Exception {
        FeeConfigurationResponseDTO dto = new FeeConfigurationResponseDTO(
                10L, "ADMIN", FeeType.ADMIN_FEE, new BigDecimal("1.2500"),
                LocalDate.of(2026, 2, 1), null, true
        );

        Page<FeeConfigurationResponseDTO> page =
                new PageImpl<>(List.of(dto), PageRequest.of(0, 20), 1);

        when(feeService.listFees(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/admin/fees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].id").value(10))
                .andExpect(jsonPath("$.content[0].type").value("ADMIN_FEE"));

        verify(feeService).listFees(any(Pageable.class));
        verifyNoMoreInteractions(feeService);
    }

    @Tag("get")
    @Test
    void listFees_shouldRespectPageableParams() throws Exception {
        when(feeService.listFees(any(Pageable.class))).thenReturn(Page.empty());

        mockMvc.perform(get("/admin/fees")
                        .param("page", "1")
                        .param("size", "5")
                        .param("sort", "id,desc"))
                .andExpect(status().isOk());

        verify(feeService).listFees(argThat(p ->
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
    void createFee_shouldReturn201() throws Exception {
        String body = createBody("ADMIN", "ADMIN_FEE", "1.2500", "2026-02-01", null, true);

        FeeConfigurationResponseDTO resp = new FeeConfigurationResponseDTO(
                10L, "ADMIN", FeeType.ADMIN_FEE, new BigDecimal("1.2500"),
                LocalDate.of(2026, 2, 1), null, true
        );

        when(feeService.createFee(any(FeeConfigurationRequestDTO.class))).thenReturn(resp);

        mockMvc.perform(post("/admin/fees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.type").value("ADMIN_FEE"));

        verify(feeService).createFee(any(FeeConfigurationRequestDTO.class));
        verifyNoMoreInteractions(feeService);
    }

    @Tag("create")
    @Tag("validation")
    @Test
    void createFee_shouldReturn400_whenNameBlank() throws Exception {
        String body = createBody("   ", "ADMIN_FEE", "1.2500", "2026-02-01", null, true);

        mockMvc.perform(post("/admin/fees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].code").value("name"))
                .andExpect(jsonPath("$[0].message").exists());

        verifyNoInteractions(feeService);
    }

    @Tag("create")
    @Tag("validation")
    @Test
    void createFee_shouldReturn400_whenTypeInvalidEnum() throws Exception {
        String body = createBody("ADMIN", "TAX", "1.2500", "2026-02-01", null, true);

        mockMvc.perform(post("/admin/fees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].code").value("InvalidEnumValue"))
                .andExpect(jsonPath("$[0].message").exists());

        verifyNoInteractions(feeService);
    }

    @Tag("create")
    @Test
    void createFee_shouldReturn400_whenOverlap() throws Exception {
        String body = createBody("ADMIN", "ADMIN_FEE", "1.2500", "2026-02-01", null, true);

        when(feeService.createFee(any(FeeConfigurationRequestDTO.class)))
                .thenThrow(new BusinessException(List.of(new ErrorModel(ErrorCode.FEE_OVERLAP_SAME_TYPE))));

        mockMvc.perform(post("/admin/fees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].code").value("FEE_OVERLAP_SAME_TYPE"));


        verify(feeService).createFee(any(FeeConfigurationRequestDTO.class));
    }

    // ================= UPDATE =================

    @Tag("update")
    @Tag("happy-path")
    @Test
    void updateFee_shouldReturn200() throws Exception {
        String body = createBody("ADMIN", "ADMIN_FEE", "1.2500", "2026-02-01", null, true);

        FeeConfigurationResponseDTO resp = new FeeConfigurationResponseDTO(
                10L, "ADMIN", FeeType.ADMIN_FEE, new BigDecimal("1.2500"),
                LocalDate.of(2026, 2, 1), null, true
        );

        when(feeService.updateFee(eq(10L), any(FeeConfigurationRequestDTO.class))).thenReturn(resp);

        mockMvc.perform(put("/admin/fees/{id}", 10L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10));

        verify(feeService).updateFee(eq(10L), any(FeeConfigurationRequestDTO.class));
        verifyNoMoreInteractions(feeService);
    }

    @Tag("update")
    @Test
    void updateFee_shouldReturn404_whenNotFound() throws Exception {
        String body = createBody("ADMIN", "ADMIN_FEE", "1.2500", "2026-02-01", null, true);

        when(feeService.updateFee(eq(999L), any(FeeConfigurationRequestDTO.class)))
                .thenThrow(new BusinessException(List.of(new ErrorModel(ErrorCode.FEE_CONFIGURATION_NOT_FOUND))));

        mockMvc.perform(put("/admin/fees/{id}", 999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$[0].code").value("FEE_CONFIGURATION_NOT_FOUND"));

        verify(feeService).updateFee(eq(999L), any(FeeConfigurationRequestDTO.class));
    }
}
