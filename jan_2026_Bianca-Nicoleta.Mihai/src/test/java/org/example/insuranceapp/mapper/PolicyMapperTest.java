package org.example.insuranceapp.mapper;

import org.example.insuranceapp.domain.policy.Policy;
import org.example.insuranceapp.domain.Broker;
import org.example.insuranceapp.domain.building.Building;
import org.example.insuranceapp.domain.client.Client;
import org.example.insuranceapp.domain.currency.Currency;
import org.example.insuranceapp.domain.enums.PolicyStatus;
import org.example.insuranceapp.web.dto.policy.PolicyResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class PolicyMapperTest {

    private PolicyMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new PolicyMapperImpl();
    }

    @Test
    void toDto_shouldMapNestedIdsCorrectly() {
        // Arrange
        Client client = new Client();
        client.setId(1L);

        Building building = new Building();
        building.setId(10L);

        Broker broker = new Broker();
        broker.setId(5L);

        Currency currency = new Currency();
        currency.setId(3L);

        Policy policy = new Policy();
        policy.setId(100L);
        policy.setPolicyNumber("POL-ABCDEFGH");
        policy.setStatus(PolicyStatus.DRAFT);
        policy.setClient(client);
        policy.setBuilding(building);
        policy.setBroker(broker);
        policy.setCurrency(currency);
        policy.setBasePremium(new BigDecimal("1000.00"));
        policy.setFinalPremium(new BigDecimal("1125.50"));
        policy.setStartDate(LocalDate.of(2026, 2, 1));
        policy.setEndDate(LocalDate.of(2027, 2, 1));

        // Act
        PolicyResponseDTO dto = mapper.toDto(policy);

        // Assert
        assertAll(
                "PolicyResponseDTO mapping",
                () -> assertNotNull(dto),
                () -> assertEquals(100L, dto.id()),
                () -> assertEquals("POL-ABCDEFGH", dto.policyNumber()),
                () -> assertEquals(PolicyStatus.DRAFT, dto.status()),
                () -> assertEquals(1L, dto.clientId()),
                () -> assertEquals(10L, dto.buildingId()),
                () -> assertEquals(5L, dto.brokerId()),
                () -> assertEquals(3L, dto.currencyId()),
                () -> assertEquals(new BigDecimal("1000.00"), dto.basePremium()),
                () -> assertEquals(new BigDecimal("1125.50"), dto.finalPremium()),
                () -> assertEquals(LocalDate.of(2026, 2, 1), dto.startDate()),
                () -> assertEquals(LocalDate.of(2027, 2, 1), dto.endDate())
        );
    }

    @Test
    void toDto_shouldReturnNull_whenEntityIsNull() {
        assertNull(mapper.toDto(null));
    }
}
