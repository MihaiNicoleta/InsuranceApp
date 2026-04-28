package org.example.insuranceapp.service;


import org.example.insuranceapp.domain.geography.City;
import org.example.insuranceapp.error.BusinessException;
import org.example.insuranceapp.mapper.CityMapper;
import org.example.insuranceapp.repository.geography.CityRepository;
import org.example.insuranceapp.repository.geography.CountyRepository;
import org.example.insuranceapp.service.impl.CityService;
import org.example.insuranceapp.web.dto.geography.CityDTO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CityServiceTest {

    @Mock
    private CityRepository cityRepository;
    @Mock
    private CountyRepository countyRepository;
    @Mock
    private CityMapper cityMapper;

    @InjectMocks
    private CityService cityService;

    @Test
    void getCitiesByCounty_shouldThrow_whenCountyNotFound() {
        when(countyRepository.existsById(99L)).thenReturn(false);
        PageRequest pageRequest = PageRequest.of(0, 20);
        assertThrows(BusinessException.class,
                () -> cityService.getCitiesByCounty(99L, pageRequest));

        verify(countyRepository).existsById(99L);
        verifyNoInteractions(cityRepository, cityMapper);
    }

    @Test
    void getCitiesByCounty_shouldReturnPage_whenCountyExists() {
        when(countyRepository.existsById(1L)).thenReturn(true);

        City city = new City();
        city.setId(10L);
        city.setName("Cluj-Napoca");
        PageRequest pageRequest = PageRequest.of(0, 20);

        Page<City> page = new PageImpl<>(List.of(city), pageRequest, 1);

        when(cityRepository.findByCountyId(eq(1L), any(Pageable.class))).thenReturn(page);
        when(cityMapper.toDto(city)).thenReturn(new CityDTO(10L, "Cluj-Napoca"));

        Page<CityDTO> result = cityService.getCitiesByCounty(1L, pageRequest);

        assertEquals(1, result.getTotalElements());
        assertEquals("Cluj-Napoca", result.getContent().getFirst().name());

        verify(countyRepository).existsById(1L);
        verify(cityRepository).findByCountyId(eq(1L), any(Pageable.class));
        verify(cityMapper).toDto(city);
    }

    @Test
    void getCitiesByCounty_shouldReturnEmptyPage_whenNoCitiesFound() {
        // Arrange
        Long countyId = 1L;
        Pageable pageable = PageRequest.of(0, 20);

        when(countyRepository.existsById(countyId)).thenReturn(true);

        Page<City> emptyPage = new PageImpl<>(List.of(), pageable, 0);
        when(cityRepository.findByCountyId(countyId, pageable)).thenReturn(emptyPage);

        // Act
        Page<CityDTO> result = cityService.getCitiesByCounty(countyId, pageable);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        assertEquals(0, result.getTotalElements());

        // Verify
        verify(countyRepository).existsById(countyId);
        verify(cityRepository).findByCountyId(countyId, pageable);
        verifyNoInteractions(cityMapper);
        verifyNoMoreInteractions(countyRepository, cityRepository);
    }
}