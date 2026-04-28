package org.example.insuranceapp.web.dto.client;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.example.insuranceapp.domain.enums.ClientType;

public record ClientRequestDTO(
        @NotNull ClientType clientType,
        @NotBlank @Size(max = 200) String name,
        @NotBlank @Size(max = 30) String identifier,
        @NotBlank @Email @Size(max = 200) String email,
        @NotBlank @Size(max = 50) String phone,
        @Size(max = 255) String addressLine
) {
}