package org.example.insuranceapp.mapper;

import org.example.insuranceapp.domain.geography.Country;
import org.example.insuranceapp.web.dto.geography.CountryDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CountryMapperTest {

    private CountryMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new CountryMapperImpl();
    }

    @Test
    void toDto_shouldMapFieldsCorrectly() {
        // Arrange
        Country country = new Country();
        country.setId(1L);
        country.setName("Romania");

        // Act
        CountryDTO dto = mapper.toDto(country);

        // Assert
        assertAll(
                "CountryDTO mapping",
                () -> assertNotNull(dto),
                () -> assertEquals(1L, dto.id()),
                () -> assertEquals("Romania", dto.name())
        );
    }
}
