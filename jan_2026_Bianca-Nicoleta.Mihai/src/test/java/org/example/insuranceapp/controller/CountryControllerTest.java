package org.example.insuranceapp.controller;

import org.example.insuranceapp.error.BusinessException;
import org.example.insuranceapp.error.CustomExceptionHandler;
import org.example.insuranceapp.error.ErrorCode;
import org.example.insuranceapp.error.ErrorModel;
import org.example.insuranceapp.service.ICountryService;
import org.example.insuranceapp.service.ICountyService;
import org.example.insuranceapp.web.controller.geography.CountryController;
import org.example.insuranceapp.web.dto.geography.CountryDTO;
import org.example.insuranceapp.web.dto.geography.CountyDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Import(CustomExceptionHandler.class)
@WebMvcTest(CountryController.class)
class CountryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ICountryService countryService;

    @MockitoBean
    private ICountyService countyService;

    @Test
    void getCountries_shouldReturn200() throws Exception {
        // Arrange
        Pageable pageable = PageRequest.of(0, 20, Sort.by("name"));
        Page<CountryDTO> page = new PageImpl<>(
                List.of(new CountryDTO(1L, "Romania")),
                pageable,
                1
        );

        when(countryService.getCountries(any(Pageable.class))).thenReturn(page);

        // Act + Assert
        mockMvc.perform(get("/brokers/countries"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].name").value("Romania"));

        verify(countryService).getCountries(any(Pageable.class));
    }

    @Test
    void getCountries_shouldRespectPageableQueryParams() throws Exception {
        // Arrange
        when(countryService.getCountries(any(Pageable.class)))
                .thenReturn(Page.empty());

        // Act + Assert
        mockMvc.perform(get("/brokers/countries")
                        .param("page", "1")
                        .param("size", "5")
                        .param("sort", "name,desc"))
                .andExpect(status().isOk());

        verify(countryService).getCountries(argThat(p ->
                p.getPageNumber() == 1
                        && p.getPageSize() == 5
                        && p.getSort().getOrderFor("name") != null
                        && p.getSort().getOrderFor("name").isDescending()
        ));
    }

    @Test
    void getCountiesByCountry_shouldReturn200() throws Exception {
        // Arrange
        Long countryId = 1L;

        Page<CountyDTO> page = new PageImpl<>(
                List.of(new CountyDTO(10L, "Cluj")),
                PageRequest.of(0, 20, Sort.by("name")),
                1
        );

        when(countyService.getCountiesByCountry(eq(countryId), any(Pageable.class))).thenReturn(page);

        // Act + Assert
        mockMvc.perform(get("/brokers/countries/{countryId}/counties", countryId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].id").value(10))
                .andExpect(jsonPath("$.content[0].name").value("Cluj"));

        verify(countyService).getCountiesByCountry(eq(countryId), any(Pageable.class));
    }

    @Test
    void getCountiesByCountry_shouldReturn404_whenCountryNotFound() throws Exception {
        // Arrange
        Long countryId = 999L;

        when(countyService.getCountiesByCountry(eq(countryId), any(Pageable.class)))
                .thenThrow(new BusinessException(List.of(new ErrorModel(ErrorCode.COUNTRY_NOT_FOUND))));

        // Act + Assert
        mockMvc.perform(get("/brokers/countries/{countryId}/counties", countryId))
                .andExpect(status().is(HttpStatus.NOT_FOUND.value()))
                .andExpect(jsonPath("$[0].code").value("COUNTRY_NOT_FOUND"));

        verify(countyService).getCountiesByCountry(eq(countryId), any(Pageable.class));
    }
}
