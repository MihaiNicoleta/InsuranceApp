package org.example.insuranceapp.service;

import org.example.insuranceapp.domain.geography.County;
import org.example.insuranceapp.error.BusinessException;
import org.example.insuranceapp.mapper.CountyMapper;
import org.example.insuranceapp.repository.geography.CountryRepository;
import org.example.insuranceapp.repository.geography.CountyRepository;
import org.example.insuranceapp.service.impl.CountyService;
import org.example.insuranceapp.web.dto.geography.CountyDTO;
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
class CountyServiceTest {

    @Mock
    private CountryRepository countryRepository;
    @Mock
    private CountyRepository countyRepository;
    @Mock
    private CountyMapper countyMapper;

    @InjectMocks
    private CountyService countyService;

    @Test
    void getCountiesByCountry_shouldThrow_whenCountryNotFound() {
        // Arrange
        when(countryRepository.existsById(99L)).thenReturn(false); // when you verify if the country exists with the id 99, returns false
        PageRequest pageRequest = PageRequest.of(0, 20);
        // Act + Assert
        assertThrows(BusinessException.class,
                () -> countyService.getCountiesByCountry(99L, pageRequest)); // verify that when I call the method it throws BusinessException

        verify(countryRepository).existsById(99L); // verify if this method was called
        verifyNoInteractions(countyRepository, countyMapper);// if the country doesn't exist we don't need to search any counties or to map anything
    }

    @Test
    void getCountiesByCountry_shouldReturnPage_whenCountryExists() {
        // Arrange
        when(countryRepository.existsById(1L)).thenReturn(true);

        County county = new County();
        county.setId(10L);
        county.setName("Cluj");

        PageRequest pageRequest = PageRequest.of(0, 20);
        Page<County> page = new PageImpl<>(List.of(county), pageRequest, 1);

        when(countyRepository.findByCountryId(eq(1L), any(Pageable.class))).thenReturn(page);
        when(countyMapper.toDto(county)).thenReturn(new CountyDTO(10L, "Cluj"));

        // Act
        Page<CountyDTO> result = countyService.getCountiesByCountry(1L, pageRequest);

        // Assert
        assertEquals(1, result.getTotalElements());
        assertEquals("Cluj", result.getContent().getFirst().name());

        verify(countryRepository).existsById(1L);
        verify(countyRepository).findByCountryId(eq(1L), any(Pageable.class));
        verify(countyMapper).toDto(county);
        verifyNoMoreInteractions(countryRepository, countyRepository, countyMapper);
    }

    @Test
    void getCountiesByCountry_shouldMapAllElements_whenMultipleCounties() {
        // Arrange
        Long countryId = 1L;
        Pageable pageable = PageRequest.of(0, 20);

        when(countryRepository.existsById(countryId)).thenReturn(true);

        County c1 = new County();
        c1.setId(10L);
        c1.setName("Cluj");

        County c2 = new County();
        c2.setId(11L);
        c2.setName("Bihor");

        Page<County> page = new PageImpl<>(List.of(c1, c2), pageable, 2);

        when(countyRepository.findByCountryId(countryId, pageable)).thenReturn(page);
        when(countyMapper.toDto(c1)).thenReturn(new CountyDTO(10L, "Cluj"));
        when(countyMapper.toDto(c2)).thenReturn(new CountyDTO(11L, "Bihor"));

        // Act
        Page<CountyDTO> result = countyService.getCountiesByCountry(countryId, pageable);

        // Assert
        assertEquals(2, result.getTotalElements());
        assertEquals(2, result.getContent().size());
        assertEquals("Cluj", result.getContent().get(0).name());
        assertEquals("Bihor", result.getContent().get(1).name());

        // Verify
        verify(countryRepository).existsById(countryId);
        verify(countyRepository).findByCountryId(countryId, pageable);
        verify(countyMapper).toDto(c1);
        verify(countyMapper).toDto(c2);
        verifyNoMoreInteractions(countryRepository, countyRepository, countyMapper);
    }

    @Test
    void getCountiesByCountry_shouldReturnEmptyPage_whenNoCountiesFound() {
        // Arrange
        Long countryId = 1L;
        Pageable pageable = PageRequest.of(0, 20);

        when(countryRepository.existsById(countryId)).thenReturn(true);

        Page<County> emptyPage = new PageImpl<>(List.of(), pageable, 0);

        when(countyRepository.findByCountryId(countryId, pageable)).thenReturn(emptyPage);

        // Act
        Page<CountyDTO> result = countyService.getCountiesByCountry(countryId, pageable);

        // Assert
        assertNotNull(result);
        assertEquals(0, result.getTotalElements());
        assertTrue(result.getContent().isEmpty());

        // Verify
        verify(countryRepository).existsById(countryId);
        verify(countyRepository).findByCountryId(countryId, pageable);
        verifyNoInteractions(countyMapper); // nothing to map
        verifyNoMoreInteractions(countryRepository, countyRepository);
    }
}