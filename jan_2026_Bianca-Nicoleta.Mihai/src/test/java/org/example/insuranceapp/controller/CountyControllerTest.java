package org.example.insuranceapp.controller;

import org.example.insuranceapp.error.BusinessException;
import org.example.insuranceapp.error.CustomExceptionHandler;
import org.example.insuranceapp.error.ErrorCode;
import org.example.insuranceapp.error.ErrorModel;
import org.example.insuranceapp.service.ICityService;
import org.example.insuranceapp.web.controller.geography.CountyController;
import org.example.insuranceapp.web.dto.geography.CityDTO;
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
@WebMvcTest(CountyController.class)
class CountyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ICityService cityService;

    @Test
    void getCitiesByCounty_shouldReturn200() throws Exception {
        // Arrange
        Long countyId = 1L;

        Page<CityDTO> page = new PageImpl<>(
                List.of(new CityDTO(10L, "Cluj-Napoca")),
                PageRequest.of(0, 20, Sort.by("name")),
                1
        );

        when(cityService.getCitiesByCounty(eq(countyId), any(Pageable.class))).thenReturn(page);

        // Act + Assert
        mockMvc.perform(get("/brokers/counties/{countyId}/cities", countyId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].id").value(10))
                .andExpect(jsonPath("$.content[0].name").value("Cluj-Napoca"));

        verify(cityService).getCitiesByCounty(eq(countyId), any(Pageable.class));
    }

    @Test
    void getCitiesByCounty_shouldRespectPageableQueryParams() throws Exception {
        // Arrange
        Long countyId = 1L;

        when(cityService.getCitiesByCounty(eq(countyId), any(Pageable.class)))
                .thenReturn(Page.empty());

        // Act + Assert
        mockMvc.perform(get("/brokers/counties/{countyId}/cities", countyId)
                        .param("page", "2")
                        .param("size", "5")
                        .param("sort", "name,desc"))
                .andExpect(status().isOk());

        verify(cityService).getCitiesByCounty(eq(countyId), argThat(p ->
                p.getPageNumber() == 2
                        && p.getPageSize() == 5
                        && p.getSort().getOrderFor("name") != null
                        && p.getSort().getOrderFor("name").isDescending()
        ));
    }

    @Test
    void getCitiesByCounty_shouldReturn404_whenCountyNotFound() throws Exception {
        // Arrange
        Long countyId = 999L;

        when(cityService.getCitiesByCounty(eq(countyId), any(Pageable.class)))
                .thenThrow(new BusinessException(List.of(new ErrorModel(ErrorCode.COUNTY_NOT_FOUND))));

        // Act + Assert
        mockMvc.perform(get("/brokers/counties/{countyId}/cities", countyId))
                .andExpect(status().is(HttpStatus.NOT_FOUND.value()))
                .andExpect(jsonPath("$[0].code").value("COUNTY_NOT_FOUND"));

        verify(cityService).getCitiesByCounty(eq(countyId), any(Pageable.class));
    }
}
