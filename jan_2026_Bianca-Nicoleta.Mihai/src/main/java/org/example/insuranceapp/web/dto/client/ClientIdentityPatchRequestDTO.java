package org.example.insuranceapp.web.dto.client;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.example.insuranceapp.domain.enums.ClientType;

public record ClientIdentityPatchRequestDTO(
        @NotNull ClientType clientType,
        @NotBlank @Size(max = 30) String identifier,
        @NotBlank @Size(max = 500) String reason
) {
}