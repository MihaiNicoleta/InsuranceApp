package org.example.insuranceapp.integration;

import org.example.insuranceapp.domain.Broker;
import org.example.insuranceapp.domain.building.Building;
import org.example.insuranceapp.domain.client.Client;
import org.example.insuranceapp.domain.currency.Currency;
import org.example.insuranceapp.domain.enums.*;
import org.example.insuranceapp.domain.geography.City;
import org.example.insuranceapp.domain.policy.Policy;
import org.example.insuranceapp.repository.currency.CurrencyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import jakarta.persistence.EntityManager;

import java.math.BigDecimal;
import java.time.LocalDate;


import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ReportControllerIT extends TestFlowBase {

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private CurrencyRepository currencyRepository;

    private final LocalDate from = LocalDate.of(2099, 1, 1);
    private final LocalDate to   = LocalDate.of(2099, 12, 31);

    @BeforeEach
    void seedData() {

        City cityA = cityRepository.findByNameIgnoreCase("Cluj-Napoca").orElseThrow();
        City cityB = cityRepository.findByNameIgnoreCase("Turda").orElseThrow();

        Currency eur = currencyRepository.findByCodeIgnoreCase("EUR").orElseThrow();
        Currency usd = currencyRepository.findByCodeIgnoreCase("USD").orElseThrow();

        // ===== Broker 1 =====
        Broker broker1 = new Broker();
        broker1.setBrokerCode("BR1");
        broker1.setName("Broker 1");
        broker1.setEmail("b1@test.com");
        broker1.setPhone("0700000001");
        broker1.setStatus(BrokerStatus.ACTIVE);
        broker1.setCommissionPercentage(BigDecimal.TEN);
        entityManager.persist(broker1);

        // ===== Broker 2 =====
        Broker broker2 = new Broker();
        broker2.setBrokerCode("BR2");
        broker2.setName("Broker 2");
        broker2.setEmail("b2@test.com");
        broker2.setPhone("0700000002");
        broker2.setStatus(BrokerStatus.ACTIVE);
        broker2.setCommissionPercentage(BigDecimal.TEN);
        entityManager.persist(broker2);

        // ===== Client =====
        Client client = new Client();
        client.setName("Test Client");
        client.setIdentifier("1234567890123");
        client.setEmail("client@test.com");
        client.setPhone("0722000000");
        client.setClientType(ClientType.INDIVIDUAL);
        entityManager.persist(client);

        // ===== Building A (Cluj) =====
        Building buildingA = new Building();
        buildingA.setOwner(client);
        buildingA.setCity(cityA);
        buildingA.setStreet("Str A");
        buildingA.setNumber("1");
        buildingA.setBuildingType(BuildingType.RESIDENTIAL);
        buildingA.setSurfaceArea(BigDecimal.valueOf(100));
        buildingA.setInsuredValue(BigDecimal.valueOf(100000));
        entityManager.persist(buildingA);

        // ===== Building B (Turda) =====
        Building buildingB = new Building();
        buildingB.setOwner(client);
        buildingB.setCity(cityB);
        buildingB.setStreet("Str B");
        buildingB.setNumber("2");
        buildingB.setBuildingType(BuildingType.COMMERCIAL);
        buildingB.setSurfaceArea(BigDecimal.valueOf(200));
        buildingB.setInsuredValue(BigDecimal.valueOf(200000));
        entityManager.persist(buildingB);

        // ===== Policies =====

        // Cluj - Broker1 - EUR
        Policy p1 = new Policy();
        p1.setPolicyNumber("POL1");
        p1.setClient(client);
        p1.setBuilding(buildingA);
        p1.setBroker(broker1);
        p1.setCurrency(eur);
        p1.setStatus(PolicyStatus.ACTIVE);
        p1.setStartDate(LocalDate.of(2099, 4, 10));
        p1.setEndDate(LocalDate.of(2099, 6, 10));
        p1.setBasePremium(BigDecimal.valueOf(100));
        p1.setFinalPremium(BigDecimal.valueOf(110));
        entityManager.persist(p1);

        // Cluj - Broker2 - USD
        Policy p2 = new Policy();
        p2.setPolicyNumber("POL2");
        p2.setClient(client);
        p2.setBuilding(buildingA);
        p2.setBroker(broker2);
        p2.setCurrency(usd);
        p2.setStatus(PolicyStatus.ACTIVE);
        p2.setStartDate(LocalDate.of(2099, 5, 10));
        p2.setEndDate(LocalDate.of(2099, 7, 10));
        p2.setBasePremium(BigDecimal.valueOf(200));
        p2.setFinalPremium(BigDecimal.valueOf(220));
        entityManager.persist(p2);

        // Turda - Broker1 - EUR
        Policy p3 = new Policy();
        p3.setPolicyNumber("POL3");
        p3.setClient(client);
        p3.setBuilding(buildingB);
        p3.setBroker(broker1);
        p3.setCurrency(eur);
        p3.setStatus(PolicyStatus.ACTIVE);
        p3.setStartDate(LocalDate.of(2099, 6, 10));
        p3.setEndDate(LocalDate.of(2099, 8, 10));
        p3.setBasePremium(BigDecimal.valueOf(300));
        p3.setFinalPremium(BigDecimal.valueOf(330));
        entityManager.persist(p3);

        entityManager.flush();
        entityManager.clear();
    }

    // ===================== TESTS =====================

    @Test
    void policiesByCity_shouldAggregateCorrectly() throws Exception {

        mockMvc.perform(get("/admin/reports/policies-by-city")
                        .param("from", from.toString())
                        .param("to", to.toString()))
                .andExpect(status().isOk())

                // Cluj EUR
                .andExpect(jsonPath("$[0].groupLabel").value("Cluj-Napoca"))
                .andExpect(jsonPath("$[0].currencyCode").value("EUR"))
                .andExpect(jsonPath("$[0].policyCount").value(1))

                // Cluj USD
                .andExpect(jsonPath("$[1].groupLabel").value("Cluj-Napoca"))
                .andExpect(jsonPath("$[1].currencyCode").value("USD"))
                .andExpect(jsonPath("$[1].policyCount").value(1))

                // Turda EUR
                .andExpect(jsonPath("$[2].groupLabel").value("Turda"))
                .andExpect(jsonPath("$[2].currencyCode").value("EUR"))
                .andExpect(jsonPath("$[2].policyCount").value(1));
    }

    @Test
    void policiesByBroker_shouldAggregateCorrectly() throws Exception {

        mockMvc.perform(get("/admin/reports/policies-by-broker")
                        .param("from", from.toString())
                        .param("to", to.toString()))
                .andExpect(status().isOk())

                // First row
                .andExpect(jsonPath("$[0].groupLabel").value("BR1 - Broker 1"))
                .andExpect(jsonPath("$[0].currencyCode").value("EUR"))
                .andExpect(jsonPath("$[0].policyCount").value(2))

                // Second row
                .andExpect(jsonPath("$[1].groupLabel").value("BR2 - Broker 2"))
                .andExpect(jsonPath("$[1].currencyCode").value("USD"))
                .andExpect(jsonPath("$[1].policyCount").value(1));
    }

    @Test
    void policiesByCity_dateRangeFilter_shouldWork() throws Exception {

        mockMvc.perform(get("/admin/reports/policies-by-city")
                        .param("from", "2099-01-01")
                        .param("to", "2099-05-01"))
                .andExpect(status().isOk())

                .andExpect(jsonPath("$[0].groupLabel").value("Cluj-Napoca"))
                .andExpect(jsonPath("$[0].currencyCode").value("EUR"))
                .andExpect(jsonPath("$[0].policyCount").value(1));
    }
}