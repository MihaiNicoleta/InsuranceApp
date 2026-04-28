package org.example.insuranceapp.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.insuranceapp.domain.currency.Currency;
import org.example.insuranceapp.error.BusinessException;
import org.example.insuranceapp.error.ErrorCode;
import org.example.insuranceapp.error.ErrorModel;
import org.example.insuranceapp.mapper.CurrencyMapper;
import org.example.insuranceapp.repository.currency.CurrencyRepository;
import org.example.insuranceapp.service.ICurrencyService;
import org.example.insuranceapp.web.dto.currency.CurrencyRequestDTO;
import org.example.insuranceapp.web.dto.currency.CurrencyResponseDTO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class CurrencyService implements ICurrencyService {

    private final CurrencyRepository currencyRepository;
    private final CurrencyMapper currencyMapper;


    @Override
    @Transactional(readOnly = true)
    public Page<CurrencyResponseDTO> listCurrencies(Pageable pageable) {
        return currencyRepository.findAll(pageable)
                .map(currencyMapper::toDto);
    }


    @Override
    public CurrencyResponseDTO createCurrency(CurrencyRequestDTO request) {
        String normalizedCode = normalizeCode(request.code());

        if (currencyRepository.existsByCodeIgnoreCase(normalizedCode)) {
            throw new BusinessException(List.of(new ErrorModel(ErrorCode.CURRENCY_CODE_ALREADY_EXISTS)));
        }

        Currency currency = currencyMapper.toEntity(
                new CurrencyRequestDTO(
                        normalizedCode,
                        request.name(),
                        request.exchangeRateToBase(),
                        request.isActive()
                )
        );

        Currency saved = currencyRepository.save(currency);
        log.info("Currency created: id={}, code={}, active={}", saved.getId(), saved.getCode(), saved.getIsActive());

        return currencyMapper.toDto(saved);
    }

    @Override
    public CurrencyResponseDTO updateCurrency(Long id, CurrencyRequestDTO request) {
        Currency existing = currencyRepository.findById(id)
                .orElseThrow(() -> new BusinessException(List.of(new ErrorModel(ErrorCode.CURRENCY_NOT_FOUND))));

        String normalizedCode = normalizeCode(request.code());

        // if you want to change the code but that code already exists -> error
        if (!normalizedCode.equalsIgnoreCase(existing.getCode())
                && currencyRepository.existsByCodeIgnoreCase(normalizedCode)) {
            throw new BusinessException(List.of(new ErrorModel(ErrorCode.CURRENCY_CODE_ALREADY_EXISTS)));
        }

        existing.setCode(normalizedCode);
        existing.setName(request.name());
        existing.setExchangeRateToBase(request.exchangeRateToBase());
        existing.setIsActive(request.isActive());

        Currency saved = currencyRepository.save(existing);
        log.info("Currency updated: id={}, code={}, active={}", saved.getId(), saved.getCode(), saved.getIsActive());

        return currencyMapper.toDto(saved);
    }

    private String normalizeCode(String code) {
        return code == null ? "" : code.trim().toUpperCase();
    }
}
