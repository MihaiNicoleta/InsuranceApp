package org.example.insuranceapp.web.dto.broker;

import jakarta.validation.constraints.*;
import org.example.insuranceapp.domain.enums.BrokerStatus;

import java.math.BigDecimal;

public record BrokerCreateRequestDTO(

        @NotBlank
        @Size(max = 50)
        String brokerCode,

        @NotBlank
        @Size(max = 200)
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

        @Digits(integer = 4, fraction = 4)
        BigDecimal commissionPercentage,

        @NotBlank
        @Size(min = 6, max = 100)
        String password
) {}