package org.example.insuranceapp.mapper;

import org.example.insuranceapp.web.dto.reports.PolicyReportRowAgg;
import org.example.insuranceapp.web.dto.reports.PolicyReportRowDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class PolicyReportMapperTest {

    private PolicyReportMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new PolicyReportMapperImpl();
    }

    @Test
    void toDto_shouldMapAggCorrectly() {
        PolicyReportRowAgg agg = new PolicyReportRowAgg(
                123L,
                "Cluj",
                "EUR",
                5L,
                new BigDecimal("5400.00"),
                new BigDecimal("26406.00")
        );

        PolicyReportRowDTO dto = mapper.toDto(agg);

        assertNotNull(dto);
        assertEquals(123L, dto.groupKey());
        assertEquals("Cluj", dto.groupLabel());
        assertEquals("EUR", dto.currencyCode());
        assertEquals(5L, dto.policyCount());
        assertEquals(new BigDecimal("5400.00"), dto.totalFinalPremium());
        assertEquals(new BigDecimal("26406.00"), dto.totalFinalPremiumInBaseCurrency());
    }

    @Test
    void toDto_shouldReturnNull_whenAggNull() {
        assertNull(mapper.toDto(null));
    }
}