package org.example.insuranceapp.web.dto.admin;

import jakarta.validation.constraints.*;
import org.example.insuranceapp.domain.enums.BrokerStatus;

import java.math.BigDecimal;

public record AdminBrokerUpdateRequestDTO(
        @NotBlank
        @Size(max = 32)
        String brokerCode,

        @NotBlank
        @Size(max = 128)
        String name,

        @NotBlank
        @Email
        @Size(max = 200)
        String email,

        @NotBlank
        @Size(max = 50)
        String phone,

        @NotNull
        BrokerStatus status,

        @DecimalMin("0.00")
        @DecimalMax("100.00")
        BigDecimal commissionPercentage
) {
}