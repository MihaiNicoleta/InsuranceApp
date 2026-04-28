package org.example.insuranceapp.web.dto.admin;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record AdminBrokerRequestDTO(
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

        @DecimalMin("0.00")
        @DecimalMax("100.00")
        BigDecimal commissionPercentage,

        @NotBlank
        @Size(min = 6, max = 100)
        String password
) {
}