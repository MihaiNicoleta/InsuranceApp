package org.example.insuranceapp.web.dto.configuration;

import jakarta.validation.constraints.*;
import org.example.insuranceapp.domain.enums.FeeType;

import java.math.BigDecimal;
import java.time.LocalDate;

public record FeeConfigurationRequestDTO(
        @NotBlank @Size(max = 128) String name,
        @NotNull FeeType type,

        @NotNull
        @Digits(integer = 4, fraction = 4)
        BigDecimal percentage,

        @NotNull LocalDate effectiveFrom,
        LocalDate effectiveTo,

        @NotNull Boolean active
) {
}
