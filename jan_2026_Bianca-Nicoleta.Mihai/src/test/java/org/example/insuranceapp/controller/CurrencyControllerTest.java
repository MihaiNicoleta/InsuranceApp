package org.example.insuranceapp.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.insuranceapp.error.BusinessException;
import org.example.insuranceapp.error.CustomExceptionHandler;
import org.example.insuranceapp.error.ErrorCode;
import org.example.insuranceapp.error.ErrorModel;
import org.example.insuranceapp.service.ICurrencyService;
import org.example.insuranceapp.web.controller.CurrencyController;
import org.example.insuranceapp.web.dto.currency.CurrencyRequestDTO;
import org.example.insuranceapp.web.dto.currency.CurrencyResponseDTO;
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
@WebMvcTest(CurrencyController.class)
class CurrencyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @MockitoBean
    private ICurrencyService currencyService;

    private String createBody(String code, String name, String exchangeRateToBase, Boolean isActive) throws Exception {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("code", code);
        body.put("name", name);
        body.put("exchangeRateToBase", exchangeRateToBase);
        body.put("isActive", isActive);
        return objectMapper.writeValueAsString(body);
    }

    // ================= LIST =================

    @Tag("get")
    @Test
    void listCurrencies_shouldReturn200() throws Exception {
        CurrencyResponseDTO dto = new CurrencyResponseDTO(1L, "RON", "Romanian Leu", new BigDecimal("1.0000"), true);

        Page<CurrencyResponseDTO> page =
                new PageImpl<>(List.of(dto), PageRequest.of(0, 20), 1);

        when(currencyService.listCurrencies(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/admin/currencies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].code").value("RON"));

        verify(currencyService).listCurrencies(any(Pageable.class));
        verifyNoMoreInteractions(currencyService);
    }

    // ================= CREATE =================

    @Tag("create")
    @Tag("happy-path")
    @Test
    void createCurrency_shouldReturn201() throws Exception {
        String body = createBody("RON", "Romanian Leu", "1.0000", true);

        CurrencyResponseDTO resp = new CurrencyResponseDTO(1L, "RON", "Romanian Leu", new BigDecimal("1.0000"), true);

        when(currencyService.createCurrency(any(CurrencyRequestDTO.class))).thenReturn(resp);

        mockMvc.perform(post("/admin/currencies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.code").value("RON"));

        verify(currencyService).createCurrency(any(CurrencyRequestDTO.class));
        verifyNoMoreInteractions(currencyService);
    }

    @Tag("create")
    @Test
    void createCurrency_shouldReturn400_whenCodeAlreadyExists() throws Exception {
        String body = createBody("RON", "Romanian Leu", "1.0000", true);

        when(currencyService.createCurrency(any(CurrencyRequestDTO.class)))
                .thenThrow(new BusinessException(List.of(new ErrorModel(ErrorCode.CURRENCY_CODE_ALREADY_EXISTS))));

        mockMvc.perform(post("/admin/currencies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].code").value("CURRENCY_CODE_ALREADY_EXISTS"));


        verify(currencyService).createCurrency(any(CurrencyRequestDTO.class));
    }


    // ================= UPDATE =================

    @Tag("update")
    @Tag("happy-path")
    @Test
    void updateCurrency_shouldReturn200() throws Exception {
        String body = createBody("RON", "Romanian Leu", "1.1000", true);

        CurrencyResponseDTO resp = new CurrencyResponseDTO(1L, "RON", "Romanian Leu", new BigDecimal("1.1000"), true);

        when(currencyService.updateCurrency(eq(1L), any(CurrencyRequestDTO.class))).thenReturn(resp);

        mockMvc.perform(put("/admin/currencies/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.exchangeRateToBase").value(1.1000));

        verify(currencyService).updateCurrency(eq(1L), any(CurrencyRequestDTO.class));
        verifyNoMoreInteractions(currencyService);
    }

    @Tag("update")
    @Test
    void updateCurrency_shouldReturn404_whenNotFound() throws Exception {
        String body = createBody("RON", "Romanian Leu", "1.1000", true);

        when(currencyService.updateCurrency(eq(999L), any(CurrencyRequestDTO.class)))
                .thenThrow(new BusinessException(List.of(new ErrorModel(ErrorCode.CURRENCY_NOT_FOUND))));

        mockMvc.perform(put("/admin/currencies/{id}", 999L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$[0].code").value("CURRENCY_NOT_FOUND"));

        verify(currencyService).updateCurrency(eq(999L), any(CurrencyRequestDTO.class));
    }
}
