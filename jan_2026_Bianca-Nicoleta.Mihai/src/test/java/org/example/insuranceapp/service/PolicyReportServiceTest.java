package org.example.insuranceapp.service;

import org.example.insuranceapp.domain.enums.BuildingType;
import org.example.insuranceapp.domain.enums.PolicyReportGroup;
import org.example.insuranceapp.domain.enums.PolicyStatus;
import org.example.insuranceapp.error.BusinessException;
import org.example.insuranceapp.mapper.PolicyReportMapper;
import org.example.insuranceapp.repository.policy.PolicyReportRepository;
import org.example.insuranceapp.service.impl.PolicyReportService;
import org.example.insuranceapp.web.dto.reports.PolicyReportFilter;
import org.example.insuranceapp.web.dto.reports.PolicyReportRowAgg;
import org.example.insuranceapp.web.dto.reports.PolicyReportRowDTO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PolicyReportServiceTest {

    @Mock
    private PolicyReportRepository reportRepository;

    @Mock
    private PolicyReportMapper reportMapper;

    @InjectMocks
    private PolicyReportService service;

    private PolicyReportFilter filter(LocalDate from, LocalDate to, PolicyStatus status, String currency, BuildingType bt) {
        return new PolicyReportFilter(from, to, status, currency, bt);
    }

    private PolicyReportRowDTO dto(Long key, String label, String cur) {
        return new PolicyReportRowDTO(
                key, label, cur, 1L,
                new BigDecimal("100.00"),
                new BigDecimal("100.00")
        );
    }

    private PolicyReportRowAgg agg(Long key, String label, String cur) {
        return new PolicyReportRowAgg(
                key, label, cur, 1L,
                new BigDecimal("100.00"),
                new BigDecimal("100.00")
        );
    }

    // ================= VALIDATION =================

    @Test
    void policiesByCountry_shouldThrow_whenFromMissing() {
        PolicyReportFilter f = filter(null, LocalDate.of(2026, 2, 10), null, null, null);

        assertThrows(BusinessException.class, () -> service.policiesByCountry(f));
        verifyNoInteractions(reportRepository, reportMapper);
    }

    @Test
    void policiesByCountry_shouldThrow_whenToMissing() {
        PolicyReportFilter f = filter(LocalDate.of(2026, 2, 10), null, null, null, null);

        assertThrows(BusinessException.class, () -> service.policiesByCountry(f));
        verifyNoInteractions(reportRepository, reportMapper);
    }

    @Test
    void policiesByCountry_shouldThrow_whenFromAfterTo() {
        PolicyReportFilter f = filter(LocalDate.of(2026, 2, 10), LocalDate.of(2026, 2, 1), null, null, null);

        assertThrows(BusinessException.class, () -> service.policiesByCountry(f));
        verifyNoInteractions(reportRepository, reportMapper);
    }

    // ================= NORMALIZATION =================

    @Test
    void policiesByCounty_shouldNormalizeCurrency_trimUppercase() {
        PolicyReportFilter f = filter(
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2025, 12, 31),
                PolicyStatus.ACTIVE,
                " eur ",
                BuildingType.RESIDENTIAL
        );

        PolicyReportRowAgg a = agg(10L, "Cluj", "EUR");

        when(reportRepository.policiesReport(
                eq(PolicyReportGroup.COUNTY),
                eq(f.from()),
                eq(f.to()),
                eq(f.status()),
                eq("EUR"),                 // ✅ normalizat
                eq(f.buildingType())
        )).thenReturn(List.of(a));

        when(reportMapper.toDto(a)).thenReturn(dto(10L, "Cluj", "EUR"));

        List<PolicyReportRowDTO> result = service.policiesByCounty(f);

        assertEquals(1, result.size());

        verify(reportRepository).policiesReport(
                PolicyReportGroup.COUNTY, f.from(), f.to(), f.status(), "EUR", f.buildingType()
        );
        verify(reportMapper).toDto(a);
        verifyNoMoreInteractions(reportRepository, reportMapper);
    }

    @Test
    void policiesByCity_shouldNormalizeCurrency_blankToNull() {
        PolicyReportFilter f = filter(
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2025, 12, 31),
                null,
                "   ",      // blank => null
                null
        );

        when(reportRepository.policiesReport(
                eq(PolicyReportGroup.CITY),
                eq(f.from()),
                eq(f.to()),
                isNull(),
                isNull(),
                isNull()
        )).thenReturn(List.of());

        List<PolicyReportRowDTO> result = service.policiesByCity(f);

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(reportRepository).policiesReport(PolicyReportGroup.CITY, f.from(), f.to(), null, null, null);
        verifyNoInteractions(reportMapper);
        verifyNoMoreInteractions(reportRepository);
    }

    // ================= MAPPING =================

    @Test
    void policiesByCity_shouldMapAllRows() {
        PolicyReportFilter f = filter(
                LocalDate.of(2025, 1, 1),
                LocalDate.of(9999, 12, 31),
                PolicyStatus.DRAFT,
                null,
                null
        );

        PolicyReportRowAgg a1 = agg(1L, "Cluj-Napoca", "RON");
        PolicyReportRowAgg a2 = agg(2L, "Bucuresti", "EUR");

        when(reportRepository.policiesReport(
                eq(PolicyReportGroup.CITY),
                eq(f.from()),
                eq(f.to()),
                eq(f.status()),
                isNull(),
                isNull()
        )).thenReturn(List.of(a1, a2));

        when(reportMapper.toDto(a1)).thenReturn(dto(1L, "Cluj-Napoca", "RON"));
        when(reportMapper.toDto(a2)).thenReturn(dto(2L, "Bucuresti", "EUR"));

        List<PolicyReportRowDTO> result = service.policiesByCity(f);

        assertEquals(2, result.size());

        verify(reportRepository).policiesReport(PolicyReportGroup.CITY, f.from(), f.to(), f.status(), null, null);
        verify(reportMapper).toDto(a1);
        verify(reportMapper).toDto(a2);
        verifyNoMoreInteractions(reportRepository, reportMapper);
    }

    @Test
    void policiesByBroker_shouldCallRepo_andMap() {
        PolicyReportFilter f = filter(
                LocalDate.of(2024, 1, 1),
                LocalDate.of(2026, 12, 31),
                null,
                "RON",
                BuildingType.COMMERCIAL
        );

        PolicyReportRowAgg a = agg(3L, "BR-003 - Broker X", "RON");

        when(reportRepository.policiesReport(
                eq(PolicyReportGroup.BROKER),
                eq(f.from()),
                eq(f.to()),
                isNull(),
                eq("RON"),
                eq(f.buildingType())
        )).thenReturn(List.of(a));

        when(reportMapper.toDto(a)).thenReturn(dto(3L, "BR-003 - Broker X", "RON"));

        List<PolicyReportRowDTO> result = service.policiesByBroker(f);

        assertEquals(1, result.size());
        assertEquals("BR-003 - Broker X", result.getFirst().groupLabel());

        verify(reportRepository).policiesReport(PolicyReportGroup.BROKER, f.from(), f.to(), null, "RON", f.buildingType());
        verify(reportMapper).toDto(a);
        verifyNoMoreInteractions(reportRepository, reportMapper);
    }

    @Test
    void policiesByCountry_shouldReturnEmptyList_whenRepoEmpty() {
        PolicyReportFilter f = filter(
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2025, 12, 31),
                null,
                null,
                null
        );

        when(reportRepository.policiesReport(
                eq(PolicyReportGroup.COUNTRY),
                eq(f.from()),
                eq(f.to()),
                isNull(),
                isNull(),
                isNull()
        )).thenReturn(List.of());

        List<PolicyReportRowDTO> result = service.policiesByCountry(f);

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(reportRepository).policiesReport(PolicyReportGroup.COUNTRY, f.from(), f.to(), null, null, null);
        verifyNoInteractions(reportMapper);
        verifyNoMoreInteractions(reportRepository);
    }
}