package org.example.insuranceapp.util;

import org.example.insuranceapp.domain.client.Client;
import org.example.insuranceapp.domain.enums.ClientType;
import org.example.insuranceapp.web.dto.client.ClientIdentityPatchRequestDTO;
import org.example.insuranceapp.web.dto.client.ClientRequestDTO;
import org.example.insuranceapp.web.dto.client.ClientResponseDTO;

public final class ClientTestDataFactory {
    private ClientTestDataFactory() {
    }

    public static ClientRequestDTO aValidClientRequest() {
        return new ClientRequestDTO(
                ClientType.INDIVIDUAL,
                "Ion Popescu",
                "1234567890123", // 13 digit CNP
                "ion@example.com",
                "0722123456",
                "Strada Principala 1"
        );
    }

    public static ClientResponseDTO aClientResponse(Long id) {
        return new ClientResponseDTO(
                id,
                ClientType.INDIVIDUAL,
                "Ion Popescu",
                "1234567890123",
                "ion@example.com",
                "0722123456",
                "Strada Principala 1"
        );
    }

    public static Client aClientEntity(Long id) {
        Client c = new Client();
        c.setId(id);
        c.setClientType(ClientType.INDIVIDUAL);
        c.setName("Ion Popescu");
        c.setIdentifier("1234567890123");
        c.setEmail("ion@example.com");
        c.setPhone("0722123456");
        c.setAddressLine("Strada Principala 1");
        return c;
    }

    public static ClientIdentityPatchRequestDTO aValidIdentityPatchRequest() {
        return new ClientIdentityPatchRequestDTO(
                ClientType.COMPANY,
                "RO987654321",
                "We need to change to company id"
        );
    }

    public static ClientIdentityPatchRequestDTO aIdentityPatchRequest(ClientType type, String identifier, String reason) {
        return new ClientIdentityPatchRequestDTO(type, identifier, reason);
    }



}
