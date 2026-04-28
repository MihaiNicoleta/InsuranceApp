package org.example.insuranceapp.mapper;

import org.example.insuranceapp.domain.client.Client;
import org.example.insuranceapp.web.dto.client.ClientRequestDTO;
import org.example.insuranceapp.web.dto.client.ClientResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.example.insuranceapp.util.ClientTestDataFactory.*;
import static org.junit.jupiter.api.Assertions.*;

class ClientMapperTest {

    private ClientMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new ClientMapperImpl();
    }

    @Test
    void toEntity_shouldMapFieldsAndIgnoreId() {
        // Arrange
        ClientRequestDTO request = aValidClientRequest();

        // Act
        Client entity = mapper.toEntity(request);

        // Assert
        assertAll(
                "Client entity mapping from ClientRequestDTO",
                () -> assertNotNull(entity),
                () -> assertNull(entity.getId(), "id should be ignored by mapper"),
                () -> assertEquals(request.clientType(), entity.getClientType()),
                () -> assertEquals(request.name(), entity.getName()),
                () -> assertEquals(request.identifier(), entity.getIdentifier()),
                () -> assertEquals(request.email(), entity.getEmail()),
                () -> assertEquals(request.phone(), entity.getPhone()),
                () -> assertEquals(request.addressLine(), entity.getAddressLine())
        );
    }

    @Test
    void toDto_shouldMapAllFieldsCorrectly() {
        // Arrange
        Client client = aClientEntity(1L);

        // Act
        ClientResponseDTO dto = mapper.toDto(client);

        // Assert
        assertAll(
                "ClientResponseDTO mapping from Client entity",
                () -> assertNotNull(dto),
                () -> assertEquals(client.getId(), dto.id()),
                () -> assertEquals(client.getClientType(), dto.clientType()),
                () -> assertEquals(client.getName(), dto.name()),
                () -> assertEquals(client.getIdentifier(), dto.identifier()),
                () -> assertEquals(client.getEmail(), dto.email()),
                () -> assertEquals(client.getPhone(), dto.phone()),
                () -> assertEquals(client.getAddressLine(), dto.addressLine())
        );
    }

    @Test
    void toDto_shouldReturnNull_whenEntityIsNull() {
        // Act
        ClientResponseDTO dto = mapper.toDto(null);

        // Assert
        assertNull(dto);
    }

    @Test
    void toEntity_shouldReturnNull_whenRequestIsNull() {
        // Act
        Client entity = mapper.toEntity(null);

        // Assert
        assertNull(entity);
    }
}
