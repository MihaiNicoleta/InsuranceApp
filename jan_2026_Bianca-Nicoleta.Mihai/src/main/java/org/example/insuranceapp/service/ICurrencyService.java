package org.example.insuranceapp.service;

import org.example.insuranceapp.web.dto.currency.CurrencyRequestDTO;
import org.example.insuranceapp.web.dto.currency.CurrencyResponseDTO;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ICurrencyService {
    Page<CurrencyResponseDTO> listCurrencies(Pageable pageable);
    CurrencyResponseDTO createCurrency(CurrencyRequestDTO request);
    CurrencyResponseDTO updateCurrency(Long id, CurrencyRequestDTO request);
}
