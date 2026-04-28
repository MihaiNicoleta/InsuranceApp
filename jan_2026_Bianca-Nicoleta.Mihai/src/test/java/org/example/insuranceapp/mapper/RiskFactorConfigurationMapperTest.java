package org.example.insuranceapp.mapper;

import org.example.insuranceapp.domain.configuration.RiskFactorConfiguration;
import org.example.insuranceapp.domain.enums.BuildingType;
import org.example.insuranceapp.domain.enums.RiskLevel;
import org.example.insuranceapp.web.dto.configuration.RiskFactorConfigurationRequestDTO;
import org.example.insuranceapp.web.dto.configuration.RiskFactorConfigurationResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class RiskFactorConfigurationMapperTest {

    private RiskFactorConfigurationMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new RiskFactorConfigurationMapperImpl();
    }

    // ================= toEntity =================

    @Test
    void toEntity_shouldMapFieldsAndIgnoreIdAndAudit() {
        // Arrange
        RiskFactorConfigurationRequestDTO request = new RiskFactorConfigurationRequestDTO(
                RiskLevel.CITY,
                10L,
                null,
                new BigDecimal("0.5000"),
                true
        );

        // Act
        RiskFactorConfiguration entity = mapper.toEntity(request);

        // Assert
        assertAll(
                "RiskFactorConfiguration mapping from request",
                () -> assertNotNull(entity),
                () -> assertNull(entity.getId(), "id should be ignored by mapper"),
                () -> assertEquals(request.level(), entity.getLevel()),
                () -> assertEquals(request.referenceId(), entity.getReferenceId()),
                () -> assertEquals(request.buildingType(), entity.getBuildingType()),
                () -> assertEquals(request.adjustmentPercentage(), entity.getAdjustmentPercentage()),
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
        RiskFactorConfiguration entity = new RiskFactorConfiguration();
        entity.setId(77L);
        entity.setLevel(RiskLevel.BUILDING_TYPE);
        entity.setReferenceId(null);
        entity.setBuildingType(BuildingType.RESIDENTIAL);
        entity.setAdjustmentPercentage(new BigDecimal("1.2500"));
        entity.setActive(true);


        // Act
        RiskFactorConfigurationResponseDTO dto = mapper.toDto(entity);

        // Assert
        assertAll(
                "RiskFactorConfigurationResponseDTO mapping",
                () -> assertNotNull(dto),
                () -> assertEquals(77L, dto.id()),
                () -> assertEquals(RiskLevel.BUILDING_TYPE, dto.level()),
                () -> assertNull(dto.referenceId()),
                () -> assertEquals(BuildingType.RESIDENTIAL, dto.buildingType()),
                () -> assertEquals(new BigDecimal("1.2500"), dto.adjustmentPercentage()),
                () -> assertEquals(Boolean.TRUE, dto.active())
        );
    }

    @Test
    void toDto_shouldReturnNull_whenEntityIsNull() {
        assertNull(mapper.toDto(null));
    }
}
