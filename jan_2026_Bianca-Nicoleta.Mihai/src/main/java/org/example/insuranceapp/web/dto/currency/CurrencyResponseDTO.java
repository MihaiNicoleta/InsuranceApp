package org.example.insuranceapp.web.dto.currency;

import java.math.BigDecimal;

public record CurrencyResponseDTO(
        Long id,
        String code,
        String name,
        BigDecimal exchangeRateToBase,
        Boolean isActive
) {
}
