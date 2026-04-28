package org.example.insuranceapp.service;

import org.example.insuranceapp.domain.currency.Currency;
import org.example.insuranceapp.error.BusinessException;
import org.example.insuranceapp.mapper.CurrencyMapper;
import org.example.insuranceapp.repository.currency.CurrencyRepository;
import org.example.insuranceapp.service.impl.CurrencyService;
import org.example.insuranceapp.web.dto.currency.CurrencyRequestDTO;
import org.example.insuranceapp.web.dto.currency.CurrencyResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CurrencyServiceTest {

    @Mock
    private CurrencyRepository currencyRepository;

    @Mock
    private CurrencyMapper currencyMapper;

    @InjectMocks
    private CurrencyService currencyService;

    private CurrencyRequestDTO request;
    private CurrencyResponseDTO response;
    private Currency entity;

    @BeforeEach
    void setUp() {
        request = new CurrencyRequestDTO(" eur ", "Euro", new BigDecimal("4.9500"), true);

        response = new CurrencyResponseDTO(1L, "EUR", "Euro", new BigDecimal("4.9500"), true);

        entity = new Currency();
        entity.setId(1L);
        entity.setCode("EUR");
        entity.setName("Euro");
        entity.setExchangeRateToBase(new BigDecimal("4.9500"));
        entity.setIsActive(true);
    }

    @Tag("list")
    @Test
    void listCurrencies_shouldReturnPage() {
        PageImpl<Currency> page = new PageImpl<>(List.of(entity), PageRequest.of(0, 20), 1);
        when(currencyRepository.findAll(any(PageRequest.class))).thenReturn(page);
        when(currencyMapper.toDto(entity)).thenReturn(response);

        Page<CurrencyResponseDTO> result = currencyService.listCurrencies(PageRequest.of(0, 20));

        assertEquals(1, result.getTotalElements());
        verify(currencyRepository).findAll(any(PageRequest.class));
        verify(currencyMapper).toDto(entity);
        verifyNoMoreInteractions(currencyRepository, currencyMapper);
    }

    @Tag("create")
    @Test
    void createCurrency_shouldCreate_whenCodeUnique() {
        when(currencyRepository.existsByCodeIgnoreCase("EUR")).thenReturn(false);

        Currency mappedEntity = new Currency();
        when(currencyMapper.toEntity(any(CurrencyRequestDTO.class))).thenReturn(mappedEntity);
        when(currencyRepository.save(mappedEntity)).thenReturn(entity);
        when(currencyMapper.toDto(entity)).thenReturn(response);

        CurrencyResponseDTO result = currencyService.createCurrency(request);

        assertNotNull(result);
        assertEquals("EUR", result.code());

        verify(currencyRepository).existsByCodeIgnoreCase("EUR");
        verify(currencyMapper).toEntity(any(CurrencyRequestDTO.class));
        verify(currencyRepository).save(mappedEntity);
        verify(currencyMapper).toDto(entity);
        verifyNoMoreInteractions(currencyRepository, currencyMapper);
    }

    @Tag("create")
    @Test
    void createCurrency_shouldThrow_whenCodeAlreadyExists() {
        when(currencyRepository.existsByCodeIgnoreCase("EUR")).thenReturn(true);

        assertThrows(BusinessException.class, () -> currencyService.createCurrency(request));

        verify(currencyRepository).existsByCodeIgnoreCase("EUR");
        verifyNoInteractions(currencyMapper);
        verifyNoMoreInteractions(currencyRepository);
    }

    @Tag("create")
    @Test
    void createCurrency_shouldNormalizeNullCodeToEmptyString() {
        CurrencyRequestDTO bad = new CurrencyRequestDTO(null, "Euro", new BigDecimal("4.9500"), true);

        when(currencyRepository.existsByCodeIgnoreCase("")).thenReturn(false);

        Currency mappedEntity = new Currency();
        when(currencyMapper.toEntity(any(CurrencyRequestDTO.class))).thenReturn(mappedEntity);
        when(currencyRepository.save(mappedEntity)).thenReturn(entity);
        when(currencyMapper.toDto(entity)).thenReturn(response);

        CurrencyResponseDTO result = currencyService.createCurrency(bad);

        assertNotNull(result);

        verify(currencyRepository).existsByCodeIgnoreCase("");
        verify(currencyMapper).toEntity(any(CurrencyRequestDTO.class));
        verify(currencyRepository).save(mappedEntity);
        verify(currencyMapper).toDto(entity);
        verifyNoMoreInteractions(currencyRepository, currencyMapper);
    }


    @Tag("update")
    @Test
    void updateCurrency_shouldUpdate_whenFoundAndNoConflict() {
        Currency existing = new Currency();
        existing.setId(1L);
        existing.setCode("RON");

        when(currencyRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(currencyRepository.existsByCodeIgnoreCase("EUR")).thenReturn(false);
        when(currencyRepository.save(existing)).thenReturn(entity);
        when(currencyMapper.toDto(entity)).thenReturn(response);

        CurrencyResponseDTO result = currencyService.updateCurrency(1L, request);

        assertNotNull(result);
        assertEquals("EUR", existing.getCode());

        verify(currencyRepository).findById(1L);
        verify(currencyRepository).existsByCodeIgnoreCase("EUR");
        verify(currencyRepository).save(existing);
        verify(currencyMapper).toDto(entity);
        verifyNoMoreInteractions(currencyRepository, currencyMapper);
    }

    @Tag("update")
    @Test
    void updateCurrency_shouldThrow_whenNotFound() {
        when(currencyRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(BusinessException.class, () -> currencyService.updateCurrency(99L, request));

        verify(currencyRepository).findById(99L);
        verifyNoInteractions(currencyMapper);
        verifyNoMoreInteractions(currencyRepository);
    }

    @Tag("update")
    @Test
    void updateCurrency_shouldThrow_whenChangingCodeToExistingOne() {
        Currency existing = new Currency();
        existing.setId(1L);
        existing.setCode("RON");

        when(currencyRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(currencyRepository.existsByCodeIgnoreCase("EUR")).thenReturn(true);

        assertThrows(BusinessException.class, () -> currencyService.updateCurrency(1L, request));

        verify(currencyRepository).findById(1L);
        verify(currencyRepository).existsByCodeIgnoreCase("EUR");
        verifyNoInteractions(currencyMapper);
        verifyNoMoreInteractions(currencyRepository);
    }

    @Tag("update")
    @Test
    void updateCurrency_shouldNotCheckUniqueness_whenCodeUnchangedIgnoreCase() {
        Currency existing = new Currency();
        existing.setId(1L);
        existing.setCode("EUR");

        when(currencyRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(currencyRepository.save(existing)).thenReturn(entity);
        when(currencyMapper.toDto(entity)).thenReturn(response);

        CurrencyResponseDTO result = currencyService.updateCurrency(1L, request);

        assertNotNull(result);
        assertEquals("EUR", existing.getCode());

        verify(currencyRepository).findById(1L);
        verify(currencyRepository, never()).existsByCodeIgnoreCase(anyString());
        verify(currencyRepository).save(existing);
        verify(currencyMapper).toDto(entity);
        verifyNoMoreInteractions(currencyRepository, currencyMapper);
    }

}
