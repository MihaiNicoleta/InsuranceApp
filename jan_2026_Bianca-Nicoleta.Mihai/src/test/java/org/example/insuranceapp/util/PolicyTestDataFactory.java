package org.example.insuranceapp.util;

import org.example.insuranceapp.domain.Broker;
import org.example.insuranceapp.domain.building.Building;
import org.example.insuranceapp.domain.client.Client;
import org.example.insuranceapp.domain.currency.Currency;
import org.example.insuranceapp.domain.enums.BrokerStatus;
import org.example.insuranceapp.domain.enums.BuildingType;
import org.example.insuranceapp.domain.enums.PolicyStatus;
import org.example.insuranceapp.domain.enums.RiskIndicator;
import org.example.insuranceapp.domain.geography.City;
import org.example.insuranceapp.domain.geography.Country;
import org.example.insuranceapp.domain.geography.County;
import org.example.insuranceapp.domain.policy.Policy;
import org.example.insuranceapp.domain.policy.PolicyAppliedAdjustment;
import org.example.insuranceapp.web.dto.policy.AppliedAdjustmentDTO;
import org.example.insuranceapp.web.dto.policy.PolicyCreateRequestDTO;
import org.example.insuranceapp.web.dto.policy.PolicyResponseDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.example.insuranceapp.util.BuildingTestDataFactory.*;

public final class PolicyTestDataFactory {

    private PolicyTestDataFactory() {
    }

    public static Client aClient(Long id) {
        Client c = new Client();
        c.setId(id);
        c.setName("Ion Pop");
        return c;
    }

    public static Broker aBroker(Long id, BrokerStatus status, BigDecimal commissionPct) {
        Broker b = new Broker();
        b.setId(id);
        b.setBrokerCode("BR-" + id);
        b.setName("Broker " + id);
        b.setStatus(status);
        b.setCommissionPercentage(commissionPct);
        return b;
    }

    public static Currency aCurrency(Long id, String code, boolean active) {
        Currency c = new Currency();
        c.setId(id);
        c.setCode(code);
        c.setIsActive(active);
        return c;
    }

    public static Building aBuildingWithGeography(Long buildingId, Client owner, BuildingType type, Set<RiskIndicator> risks) {
        var req = aValidBuildingRequest();

        Country country = new Country();
        country.setId(1L);
        country.setName("Romania");

        County county = new County();
        county.setId(5L);
        county.setName("Cluj");
        county.setCountry(country);

        City city = new City();
        city.setId(10L);
        city.setName("Cluj-Napoca");
        city.setCounty(county);

        Building b = aBuildingEntity(buildingId, owner, city, req);
        b.setBuildingType(type);
        b.setRiskIndicators(risks); // can be null too in some tests
        return b;
    }

    public static PolicyCreateRequestDTO aValidCreateRequest(Long clientId, Long buildingId, Long brokerId, Long currencyId) {
        return new PolicyCreateRequestDTO(
                clientId,
                buildingId,
                brokerId,
                currencyId,
                new BigDecimal("100.00"),
                LocalDate.of(2026, 2, 10),
                LocalDate.of(2026, 3, 10)
        );
    }

    public static Policy aPolicyEntity(Long id,
                                       String policyNumber,
                                       PolicyStatus status,
                                       Client client,
                                       Building building,
                                       Broker broker,
                                       Currency currency,
                                       LocalDate start,
                                       LocalDate end,
                                       BigDecimal base,
                                       BigDecimal fin) {
        Policy p = new Policy();
        p.setId(id);
        p.setPolicyNumber(policyNumber);
        p.setStatus(status);
        p.setClient(client);
        p.setBuilding(building);
        p.setBroker(broker);
        p.setCurrency(currency);
        p.setStartDate(start);
        p.setEndDate(end);
        p.setBasePremium(base);
        p.setFinalPremium(fin);
        return p;
    }

    public static PolicyAppliedAdjustment aAppliedAdjustment(Policy policy, String json) {
        PolicyAppliedAdjustment paa = new PolicyAppliedAdjustment();
        paa.setPolicyId(500L);
        paa.setPolicy(policy);
        paa.setAdjustmentsJson(json);
        return paa;
    }

    public static List<AppliedAdjustmentDTO> someAdjustments() {
        return List.of(
                new AppliedAdjustmentDTO("BROKER_COMMISSION", "BROKER:10", new BigDecimal("2.0000")),
                new AppliedAdjustmentDTO("FEE_CONFIGURATION", "FEE:1", new BigDecimal("1.0000"))
        );
    }

    public static PolicyResponseDTO aPolicyResponse(Policy p) {
        return new PolicyResponseDTO(
                p.getId(),
                p.getPolicyNumber(),
                p.getStatus(),
                p.getClient().getId(),
                p.getBuilding().getId(),
                p.getBroker().getId(),
                p.getCurrency().getId(),
                p.getBasePremium(),
                p.getFinalPremium(),
                p.getStartDate(),
                p.getEndDate()
        );
    }
}
