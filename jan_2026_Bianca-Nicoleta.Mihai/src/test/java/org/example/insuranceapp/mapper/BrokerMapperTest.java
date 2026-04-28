package org.example.insuranceapp.mapper;

import org.example.insuranceapp.domain.Broker;
import org.example.insuranceapp.domain.enums.BrokerStatus;
import org.example.insuranceapp.web.dto.broker.BrokerRequestDTO;
import org.example.insuranceapp.web.dto.broker.BrokerResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class BrokerMapperTest {

    private BrokerMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new BrokerMapperImpl();
    }

    // ================= toEntity =================

    @Test
    void toEntity_shouldMapFieldsAndIgnoreIdAndAudit() {
        // Arrange
        BrokerRequestDTO request = new BrokerRequestDTO(
                "BR-001",
                "Broker Test",
                "broker@test.com",
                "0712345678",
                BrokerStatus.ACTIVE,
                new BigDecimal("2.5000")
        );

        // Act
        Broker entity = mapper.toEntity(request);

        // Assert
        assertAll(
                "Broker mapping from request",
                () -> assertNotNull(entity),
                () -> assertNull(entity.getId(), "id should be ignored by mapper"),
                () -> assertNull(entity.getCreatedAt(), "createdAt should be ignored by mapper"),
                () -> assertNull(entity.getUpdatedAt(), "updatedAt should be ignored by mapper"),

                () -> assertEquals("BR-001", entity.getBrokerCode()),
                () -> assertEquals("Broker Test", entity.getName()),
                () -> assertEquals("broker@test.com", entity.getEmail()),
                () -> assertEquals("0712345678", entity.getPhone()),
                () -> assertEquals(BrokerStatus.ACTIVE, entity.getStatus()),
                () -> assertEquals(new BigDecimal("2.5000"), entity.getCommissionPercentage())
        );
    }

    @Test
    void toEntity_shouldReturnNull_whenRequestIsNull() {
        assertNull(mapper.toEntity(null));
    }

    // ================= toDto =================

    @Test
    void toDto_shouldMapFieldsCorrectly() {
        // Arrange
        Broker entity = new Broker();
        entity.setId(10L);
        entity.setBrokerCode("BR-001");
        entity.setName("Broker Test");
        entity.setEmail("broker@test.com");
        entity.setPhone("0712345678");
        entity.setStatus(BrokerStatus.ACTIVE);
        entity.setCommissionPercentage(new BigDecimal("2.5000"));
        entity.setCreatedAt(Instant.now().minusSeconds(3600));
        entity.setUpdatedAt(Instant.now());

        // Act
        BrokerResponseDTO dto = mapper.toDto(entity);

        // Assert
        assertAll(
                "BrokerResponseDTO mapping",
                () -> assertNotNull(dto),
                () -> assertEquals(10L, dto.id()),
                () -> assertEquals("BR-001", dto.brokerCode()),
                () -> assertEquals("Broker Test", dto.name()),
                () -> assertEquals("broker@test.com", dto.email()),
                () -> assertEquals("0712345678", dto.phone()),
                () -> assertEquals(BrokerStatus.ACTIVE, dto.status()),
                () -> assertEquals(new BigDecimal("2.5000"), dto.commissionPercentage()),
                () -> assertNotNull(dto.createdAt()),
                () -> assertNotNull(dto.updatedAt())
        );
    }

    @Test
    void toDto_shouldReturnNull_whenEntityIsNull() {
        assertNull(mapper.toDto(null));
    }
}
