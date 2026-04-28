package org.example.insuranceapp.service;


import org.example.insuranceapp.domain.geography.Country;
import org.example.insuranceapp.mapper.CountryMapper;
import org.example.insuranceapp.repository.geography.CountryRepository;
import org.example.insuranceapp.service.impl.CountryService;
import org.example.insuranceapp.web.dto.geography.CountryDTO;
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
class CountryServiceTest {

    @Mock
    private CountryRepository countryRepository;
    @Mock
    private CountryMapper countryMapper;

    @InjectMocks
    private CountryService countryService;

    @Test
    void getCountries_shouldReturnPage() {
        Country c = new Country();
        c.setId(1L);
        c.setName("Romania");

        Page<Country> page = new PageImpl<>(List.of(c), PageRequest.of(0, 20), 1);

        when(countryRepository.findAll(any(Pageable.class))).thenReturn(page);
        when(countryMapper.toDto(c)).thenReturn(new CountryDTO(1L, "Romania"));

        Page<CountryDTO> result = countryService.getCountries(PageRequest.of(0, 20));

        assertEquals(1, result.getTotalElements());
        assertEquals("Romania", result.getContent().getFirst().name());

        verify(countryRepository).findAll(any(Pageable.class));
        verify(countryMapper).toDto(c);
    }

    @Test
    void getCountries_shouldReturnEmptyPage_whenNoCountriesFound() {
        // Arrange
        Pageable pageable = PageRequest.of(0, 10);
        Page<Country> emptyPage = new PageImpl<>(List.of(), pageable, 0);

        when(countryRepository.findAll(pageable)).thenReturn(emptyPage);

        // Act
        Page<CountryDTO> result = countryService.getCountries(pageable);

        // Assert
        assertTrue(result.isEmpty());

        verify(countryRepository).findAll(pageable);
        verifyNoInteractions(countryMapper);
        verifyNoMoreInteractions(countryRepository);
    }

}