package org.example.insuranceapp.mapper;

import org.example.insuranceapp.domain.building.Building;
import org.example.insuranceapp.domain.client.Client;
import org.example.insuranceapp.domain.enums.BuildingType;
import org.example.insuranceapp.domain.enums.RiskIndicator;
import org.example.insuranceapp.domain.geography.City;
import org.example.insuranceapp.domain.geography.Country;
import org.example.insuranceapp.domain.geography.County;
import org.example.insuranceapp.util.BuildingTestDataFactory;
import org.example.insuranceapp.web.dto.building.BuildingRequestDTO;
import org.example.insuranceapp.web.dto.building.BuildingResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class BuildingMapperTest {

    private BuildingMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new BuildingMapperImpl();
    }


    private Country aCountry(Long id, String name) {
        Country c = new Country();
        c.setId(id);
        c.setName(name);
        return c;
    }

    private County aCounty(Long id, String name, Country country) {
        County c = new County();
        c.setId(id);
        c.setName(name);
        c.setCountry(country);
        return c;
    }

    private City aCity(Long id, String name, County county) {
        City c = new City();
        c.setId(id);
        c.setName(name);
        c.setCounty(county);
        return c;
    }

    private Client aClient(Long id) {
        Client owner = new Client();
        owner.setId(id);
        owner.setName("Ion Proprietar");
        return owner;
    }

    // ================= toEntity =================

    @Test
    void toEntity_shouldMapFieldsCorrectly() {
        // Arrange
        BuildingRequestDTO dto = BuildingTestDataFactory.aValidBuildingRequest();
        Client owner = aClient(1L);

        City city = new City();
        city.setId(dto.cityId());

        // Act
        Building building = mapper.toEntity(dto, owner, city);

        // Assert
        assertAll(
                "Building entity mapping from BuildingRequestDTO + owner + city",
                () -> assertNotNull(building),
                () -> assertNull(building.getId(), "id should be ignored by mapper"),
                () -> assertEquals(owner, building.getOwner()),
                () -> assertEquals(city, building.getCity()),
                () -> assertEquals(dto.street(), building.getStreet()),
                () -> assertEquals(dto.number(), building.getNumber()),
                () -> assertEquals(dto.constructionYear(), building.getConstructionYear()),
                () -> assertEquals(dto.buildingType(), building.getBuildingType()),
                () -> assertEquals(dto.floors(), building.getFloors()),
                () -> assertEquals(dto.surfaceArea(), building.getSurfaceArea()),
                () -> assertEquals(dto.insuredValue(), building.getInsuredValue()),
                () -> assertEquals(dto.riskIndicators(), building.getRiskIndicators())
        );
    }

    @Test
    void toEntity_shouldSetFloorsToZero_whenFloorsIsNullInDto() {
        // Arrange
        BuildingRequestDTO dto = new BuildingRequestDTO(
                10L,
                "Strada Principala",
                "12A",
                2005,
                BuildingType.RESIDENTIAL,
                null, // floors null
                BigDecimal.valueOf(120.50),
                BigDecimal.valueOf(150_000),
                Set.of(RiskIndicator.FIRE_RISK)
        );

        Client owner = aClient(1L);
        City city = new City();
        city.setId(dto.cityId());

        // Act
        Building building = mapper.toEntity(dto, owner, city);

        // Assert
        assertAll(
                "floors default mapping",
                () -> assertNotNull(building),
                () -> assertEquals(0, building.getFloors(), "floors should default to 0 when null")
        );
    }

    // ================= toDto =================

    @Test
    void toDto_shouldMapNestedFieldsCorrectly() {
        // Arrange
        Country country = aCountry(1L, "Romania");
        County county = aCounty(5L, "Cluj", country);
        City city = aCity(10L, "Cluj-Napoca", county);
        Client owner = aClient(1L);

        BuildingRequestDTO req = BuildingTestDataFactory.aValidBuildingRequest();

        Building building = BuildingTestDataFactory.aBuildingEntity(100L, owner, city, req);

        building.setRiskIndicators(Set.of(RiskIndicator.FIRE_RISK));

        // Act
        BuildingResponseDTO dto = mapper.toDto(building);

        // Assert
        assertAll(
                "BuildingResponseDTO mapping from Building entity",
                () -> assertNotNull(dto),
                () -> assertEquals(100L, dto.id()),
                () -> assertEquals(1L, dto.ownerClientId()),

                () -> assertEquals(10L, dto.cityId()),
                () -> assertEquals("Cluj-Napoca", dto.cityName()),

                () -> assertEquals(5L, dto.countyId()),
                () -> assertEquals("Cluj", dto.countyName()),

                () -> assertEquals(1L, dto.countryId()),
                () -> assertEquals("Romania", dto.countryName()),

                () -> assertEquals(req.street(), dto.street()),
                () -> assertEquals(req.number(), dto.number()),
                () -> assertEquals(req.constructionYear(), dto.constructionYear()),
                () -> assertEquals(req.buildingType(), dto.buildingType()),
                () -> assertEquals(req.floors() == null ? 0 : req.floors(), dto.floors()),

                () -> assertEquals(req.surfaceArea(), dto.surfaceArea()),
                () -> assertEquals(req.insuredValue(), dto.insuredValue()),
                () -> assertEquals(Set.of(RiskIndicator.FIRE_RISK), dto.riskIndicators())
        );
    }

    @Test
    void toDto_shouldReturnNull_whenEntityIsNull() {
        // Act
        BuildingResponseDTO dto = mapper.toDto(null);

        // Assert
        assertNull(dto);
    }
}
