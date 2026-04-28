package org.example.insuranceapp.mapper;

import org.example.insuranceapp.domain.currency.Currency;
import org.example.insuranceapp.web.dto.currency.CurrencyRequestDTO;
import org.example.insuranceapp.web.dto.currency.CurrencyResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import static org.junit.jupiter.api.Assertions.*;

class CurrencyMapperTest {

    private CurrencyMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new CurrencyMapperImpl();
    }

    // ================= toEntity =================

    @Test
    void toEntity_shouldMapFieldsAndIgnoreIdAndAudit() {
        // Arrange
        CurrencyRequestDTO request = new CurrencyRequestDTO(
                "RON",
                "Romanian Leu",
                new BigDecimal("1.0000"),
                true
        );

        // Act
        Currency entity = mapper.toEntity(request);

        // Assert
        assertAll(
                "Currency mapping from request",
                () -> assertNotNull(entity),
                () -> assertNull(entity.getId(), "id should be ignored by mapper"),
                () -> assertNull(entity.getCreatedAt(), "createdAt should be ignored by mapper"),
                () -> assertNull(entity.getUpdatedAt(), "updatedAt should be ignored by mapper"),

                () -> assertEquals("RON", entity.getCode()),
                () -> assertEquals("Romanian Leu", entity.getName()),
                () -> assertEquals(new BigDecimal("1.0000"), entity.getExchangeRateToBase()),
                () -> assertEquals(Boolean.TRUE, entity.getIsActive())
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
        Currency entity = new Currency();
        entity.setId(1L);
        entity.setCode("RON");
        entity.setName("Romanian Leu");
        entity.setExchangeRateToBase(new BigDecimal("1.0000"));
        entity.setIsActive(true);
        entity.setCreatedAt(OffsetDateTime.now().minusHours(1));
        entity.setUpdatedAt(OffsetDateTime.now());

        // Act
        CurrencyResponseDTO dto = mapper.toDto(entity);

        // Assert
        assertAll(
                "CurrencyResponseDTO mapping",
                () -> assertNotNull(dto),
                () -> assertEquals(1L, dto.id()),
                () -> assertEquals("RON", dto.code()),
                () -> assertEquals("Romanian Leu", dto.name()),
                () -> assertEquals(new BigDecimal("1.0000"), dto.exchangeRateToBase()),
                () -> assertEquals(Boolean.TRUE, dto.isActive())
        );
    }

    @Test
    void toDto_shouldReturnNull_whenEntityIsNull() {
        assertNull(mapper.toDto(null));
    }
}
