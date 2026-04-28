package org.example.insuranceapp.web.dto.client;

import org.example.insuranceapp.domain.enums.ClientType;

public record ClientResponseDTO(
        Long id,
        ClientType clientType,
        String name,
        String identifier,
        String email,
        String phone,
        String addressLine
) {
}