package org.example.insuranceapp.controller;

import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.example.insuranceapp.domain.enums.BuildingType;
import org.example.insuranceapp.domain.enums.PolicyStatus;
import org.example.insuranceapp.error.BusinessException;
import org.example.insuranceapp.error.CustomExceptionHandler;
import org.example.insuranceapp.error.ErrorCode;
import org.example.insuranceapp.error.ErrorModel;
import org.example.insuranceapp.service.IPolicyReportService;
import org.example.insuranceapp.web.controller.ReportController;
import org.example.insuranceapp.web.dto.reports.PolicyReportFilter;
import org.example.insuranceapp.web.dto.reports.PolicyReportRowDTO;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Import(CustomExceptionHandler.class)
@WebMvcTest(ReportController.class)
class ReportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IPolicyReportService reportService;

    private PolicyReportRowDTO row(String currency) {
        return new PolicyReportRowDTO(
                1L,
                "Romania",
                currency,
                3L,
                new BigDecimal("3210.00"),
                new BigDecimal("3210.00")
        );
    }

    @Tag("get")
    @Test
    void policiesByCountry_shouldReturn200_andCallServiceWithCorrectFilter() throws Exception {
        when(reportService.policiesByCountry(any())).thenReturn(List.of(row("RON")));

        mockMvc.perform(get("/admin/reports/policies-by-country")
                        .param("from", "2025-01-01")
                        .param("to", "2025-12-31")
                        .param("status", "ACTIVE")
                        .param("currency", "eur")
                        .param("buildingType", "RESIDENTIAL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].groupKey").value(1))          // ✅ numeric, nu "1"
                .andExpect(jsonPath("$[0].groupLabel").value("Romania"))
                .andExpect(jsonPath("$[0].currencyCode").value("RON"))
                .andExpect(jsonPath("$[0].policyCount").value(3));

        ArgumentCaptor<PolicyReportFilter> captor = ArgumentCaptor.forClass(PolicyReportFilter.class);
        verify(reportService).policiesByCountry(captor.capture());

        PolicyReportFilter f = captor.getValue();
        assertEquals(LocalDate.of(2025, 1, 1), f.from());
        assertEquals(LocalDate.of(2025, 12, 31), f.to());
        assertEquals(PolicyStatus.ACTIVE, f.status());
        assertEquals("eur", f.currencyCode());
        assertEquals(BuildingType.RESIDENTIAL, f.buildingType());

        verifyNoMoreInteractions(reportService);
    }

    @Tag("get")
    @Test
    void policiesByCounty_shouldReturn200() throws Exception {
        when(reportService.policiesByCounty(any())).thenReturn(List.of(row("RON")));

        mockMvc.perform(get("/admin/reports/policies-by-county")
                        .param("from", "2025-01-01")
                        .param("to", "2025-12-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        verify(reportService).policiesByCounty(any(PolicyReportFilter.class));
        verifyNoMoreInteractions(reportService);
    }

    @Tag("get")
    @Test
    void policiesByCity_shouldReturn200() throws Exception {
        when(reportService.policiesByCity(any())).thenReturn(List.of(row("EUR")));

        mockMvc.perform(get("/admin/reports/policies-by-city")
                        .param("from", "2025-01-01")
                        .param("to", "2025-12-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].currencyCode").value("EUR"));

        verify(reportService).policiesByCity(any(PolicyReportFilter.class));
        verifyNoMoreInteractions(reportService);
    }

    @Tag("get")
    @Test
    void policiesByBroker_shouldReturn200() throws Exception {
        when(reportService.policiesByBroker(any())).thenReturn(List.of(row("RON")));

        mockMvc.perform(get("/admin/reports/policies-by-broker")
                        .param("from", "2025-01-01")
                        .param("to", "2025-12-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        verify(reportService).policiesByBroker(any(PolicyReportFilter.class));
        verifyNoMoreInteractions(reportService);
    }

    @Tag("get")
    @Test
    void policiesByCountry_shouldReturn400_whenInvalidDateRangeFromService() throws Exception {
        when(reportService.policiesByCountry(any()))
                .thenThrow(new BusinessException(List.of(new ErrorModel(ErrorCode.INVALID_DATE_RANGE))));

        mockMvc.perform(get("/admin/reports/policies-by-country")
                        .param("from", "2026-02-10")
                        .param("to", "2026-02-01"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].code").value("INVALID_DATE_RANGE"))
                .andExpect(jsonPath("$[0].message").exists());

        verify(reportService).policiesByCountry(any(PolicyReportFilter.class));
        verifyNoMoreInteractions(reportService);
    }

    @Tag("get")
    @Test
    void policiesByCountry_shouldReturn400_whenStatusEnumInvalid() throws Exception {
        mockMvc.perform(get("/admin/reports/policies-by-country")
                        .param("from", "2025-01-01")
                        .param("to", "2025-12-31")
                        .param("status", "ENABLED"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].code").value("InvalidEnumValue"))
                .andExpect(jsonPath("$[0].message").value(org.hamcrest.Matchers.containsString("status")))
                .andExpect(jsonPath("$[0].message").value(org.hamcrest.Matchers.containsString("Allowed values")));

        verifyNoInteractions(reportService);
    }

    @Tag("get")
    @Test
    void policiesByCountry_shouldReturn400_whenBuildingTypeEnumInvalid() throws Exception {
        mockMvc.perform(get("/admin/reports/policies-by-country")
                        .param("from", "2025-01-01")
                        .param("to", "2025-12-31")
                        .param("buildingType", "HOUSE"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].code").value("InvalidEnumValue"))
                .andExpect(jsonPath("$[0].message").value(org.hamcrest.Matchers.containsString("buildingType")))
                .andExpect(jsonPath("$[0].message").value(org.hamcrest.Matchers.containsString("Allowed values")));

        verifyNoInteractions(reportService);
    }

    @Tag("get")
    @Test
    void policiesExportXlsx_shouldReturn200_andXlsxWith4Sheets() throws Exception {
        when(reportService.policiesByCountry(any())).thenReturn(List.of(row("RON")));
        when(reportService.policiesByCounty(any())).thenReturn(List.of(row("EUR")));
        when(reportService.policiesByCity(any())).thenReturn(List.of(row("RON")));
        when(reportService.policiesByBroker(any())).thenReturn(List.of(row("USD")));

        var result = mockMvc.perform(get("/admin/reports/policies-export.xlsx")
                        .param("from", "2025-01-01")
                        .param("to", "2025-12-31"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE,
                        org.hamcrest.Matchers.startsWith("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")))
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION,
                        org.hamcrest.Matchers.containsString(
                                "attachment; filename=\"policies-report_ALL_2025-01-01_to_2025-12-31.xlsx\""
                        )))
                .andReturn();

        byte[] bytes = result.getResponse().getContentAsByteArray();
        assertNotNull(bytes);
        assertTrue(bytes.length > 100);

        try (Workbook wb = new XSSFWorkbook(new ByteArrayInputStream(bytes))) {
            assertEquals(4, wb.getNumberOfSheets());
            assertNotNull(wb.getSheet("By Country"));
            assertNotNull(wb.getSheet("By County"));
            assertNotNull(wb.getSheet("By City"));
            assertNotNull(wb.getSheet("By Broker"));
        }

        verify(reportService).policiesByCountry(any(PolicyReportFilter.class));
        verify(reportService).policiesByCounty(any(PolicyReportFilter.class));
        verify(reportService).policiesByCity(any(PolicyReportFilter.class));
        verify(reportService).policiesByBroker(any(PolicyReportFilter.class));
        verifyNoMoreInteractions(reportService);
    }
}