package org.example.insuranceapp.web.dto.currency;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record CurrencyRequestDTO(
        @NotBlank
        @Size(min = 3, max = 3)
        String code,

        @NotBlank
        @Size(max = 64)
        String name,

        @NotNull
        @DecimalMin(value = "0.000001", inclusive = true)
        @Digits(integer = 12, fraction = 6)
        BigDecimal exchangeRateToBase,

        @NotNull
        Boolean isActive
) {
}
