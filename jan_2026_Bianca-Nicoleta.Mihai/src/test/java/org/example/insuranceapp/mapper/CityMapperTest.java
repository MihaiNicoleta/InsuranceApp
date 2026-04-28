package org.example.insuranceapp.mapper;

import org.example.insuranceapp.domain.geography.City;
import org.example.insuranceapp.web.dto.geography.CityDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CityMapperTest {

    private CityMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new CityMapperImpl();
    }

    @Test
    void toDto_shouldMapFieldsCorrectly() {
        // Arrange
        City city = new City();
        city.setId(100L);
        city.setName("Cluj-Napoca");

        // Act
        CityDTO dto = mapper.toDto(city);

        // Assert
        assertAll(
                "CityDTO mapping",
                () -> assertNotNull(dto),
                () -> assertEquals(100L, dto.id()),
                () -> assertEquals("Cluj-Napoca", dto.name())
        );
    }
}
