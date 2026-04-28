package org.example.insuranceapp.mapper;

import org.example.insuranceapp.domain.geography.County;
import org.example.insuranceapp.web.dto.geography.CountyDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CountyMapperTest {

    private CountyMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new CountyMapperImpl();
    }

    @Test
    void toDto_shouldMapFieldsCorrectly() {
        // Arrange
        County county = new County();
        county.setId(10L);
        county.setName("Cluj");

        // Act
        CountyDTO dto = mapper.toDto(county);

        // Assert
        assertAll(
                "CountyDTO mapping",
                () -> assertNotNull(dto),
                () -> assertEquals(10L, dto.id()),
                () -> assertEquals("Cluj", dto.name())
        );
    }
}
