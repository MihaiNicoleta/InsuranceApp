package org.example.insuranceapp.web.dto.policy;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PolicyCreateRequestDTO(
        @NotNull Long clientId,
        @NotNull Long buildingId,
        @NotNull Long brokerId,
        @NotNull Long currencyId,

        @NotNull
        @DecimalMin(value = "0.00", inclusive = false)
        @Digits(integer = 13, fraction = 2)
        BigDecimal basePremium,

        @NotNull LocalDate startDate,
        @NotNull LocalDate endDate
) {
}
