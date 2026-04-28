package org.example.insuranceapp.mapper;

import org.example.insuranceapp.domain.configuration.FeeConfiguration;
import org.example.insuranceapp.domain.enums.FeeType;
import org.example.insuranceapp.web.dto.configuration.FeeConfigurationRequestDTO;
import org.example.insuranceapp.web.dto.configuration.FeeConfigurationResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class FeeConfigurationMapperTest {

    private FeeConfigurationMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new FeeConfigurationMapperImpl();
    }

    // ================= toEntity =================

    @Test
    void toEntity_shouldMapFieldsAndIgnoreIdAndAudit() {
        // Arrange
        FeeConfigurationRequestDTO request = new FeeConfigurationRequestDTO(
                "ADMIN",
                FeeType.ADMIN_FEE,
                new BigDecimal("1.2500"),
                LocalDate.of(2026, 2, 1),
                null,
                true
        );

        // Act
        FeeConfiguration entity = mapper.toEntity(request);

        // Assert
        assertAll(
                "FeeConfiguration mapping from request",
                () -> assertNotNull(entity),
                () -> assertNull(entity.getId(), "id should be ignored by mapper"),
                () -> assertEquals(request.name(), entity.getName()),
                () -> assertEquals(request.type(), entity.getType()),
                () -> assertEquals(request.percentage(), entity.getPercentage()),
                () -> assertEquals(request.effectiveFrom(), entity.getEffectiveFrom()),
                () -> assertEquals(request.effectiveTo(), entity.getEffectiveTo()),
                () -> assertEquals(request.active(), entity.isActive())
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
        FeeConfiguration entity = new FeeConfiguration();
        entity.setId(9L);
        entity.setName("ADMIN");
        entity.setType(FeeType.ADMIN_FEE);
        entity.setPercentage(new BigDecimal("1.2500"));
        entity.setEffectiveFrom(LocalDate.of(2026, 2, 1));
        entity.setEffectiveTo(null);
        entity.setActive(true);


        // Act
        FeeConfigurationResponseDTO dto = mapper.toDto(entity);

        // Assert
        assertAll(
                "FeeConfigurationResponseDTO mapping",
                () -> assertNotNull(dto),
                () -> assertEquals(9L, dto.id()),
                () -> assertEquals("ADMIN", dto.name()),
                () -> assertEquals(FeeType.ADMIN_FEE, dto.type()),
                () -> assertEquals(new BigDecimal("1.2500"), dto.percentage()),
                () -> assertEquals(LocalDate.of(2026, 2, 1), dto.effectiveFrom()),
                () -> assertNull(dto.effectiveTo()),
                () -> assertEquals(Boolean.TRUE, dto.active())
        );
    }

    @Test
    void toDto_shouldReturnNull_whenEntityIsNull() {
        assertNull(mapper.toDto(null));
    }
}
