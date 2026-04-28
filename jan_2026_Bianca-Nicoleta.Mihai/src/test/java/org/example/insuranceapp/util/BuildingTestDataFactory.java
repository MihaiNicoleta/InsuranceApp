package org.example.insuranceapp.util;

import org.example.insuranceapp.domain.building.Building;
import org.example.insuranceapp.domain.geography.City;
import org.example.insuranceapp.domain.client.Client;
import org.example.insuranceapp.domain.enums.BuildingType;
import org.example.insuranceapp.domain.enums.RiskIndicator;
import org.example.insuranceapp.web.dto.building.BuildingRequestDTO;
import org.example.insuranceapp.web.dto.building.BuildingResponseDTO;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

public final class BuildingTestDataFactory {

    private BuildingTestDataFactory() {
    }

    public static BuildingRequestDTO aValidBuildingRequest() {
        return new BuildingRequestDTO(
                10L,
                "Strada Principala",
                "12A",
                2005,
                BuildingType.RESIDENTIAL,
                2,
                BigDecimal.valueOf(120.50),
                BigDecimal.valueOf(150_000),
                Set.of(RiskIndicator.FIRE_RISK, RiskIndicator.EARTHQUAKE_ZONE)
        );
    }

    public static BuildingResponseDTO aBuildingResponse(Long buildingId, Long clientId) {
        return new BuildingResponseDTO(
                buildingId,
                clientId,
                10L, "Cluj-Napoca",
                5L, "Cluj",
                1L, "Romania",
                "Strada Principala",
                "12A",
                2005,
                BuildingType.RESIDENTIAL,
                2,
                BigDecimal.valueOf(120.50),
                BigDecimal.valueOf(150_000),
                Set.of(RiskIndicator.FIRE_RISK)
        );
    }

    public static Building aBuildingEntity(Long id, Client owner, City city, BuildingRequestDTO req) {
        Building b = new Building();
        b.setId(id);
        b.setOwner(owner);
        b.setCity(city);
        b.setStreet(req.street());
        b.setNumber(req.number());
        b.setConstructionYear(req.constructionYear());
        b.setBuildingType(req.buildingType());
        b.setFloors(req.floors() == null ? 0 : req.floors());
        b.setSurfaceArea(req.surfaceArea());
        b.setInsuredValue(req.insuredValue());
        if (req.riskIndicators() == null) {
            b.setRiskIndicators(new HashSet<>());
        } else {
            b.setRiskIndicators(new HashSet<>(req.riskIndicators()));
        }
        return b;
    }
}
