package org.example.insuranceapp.web.dto.reports;

import org.example.insuranceapp.domain.enums.PolicyStatus;
import org.example.insuranceapp.domain.enums.BuildingType;

import java.time.LocalDate;

public record PolicyReportFilter(
        LocalDate from,
        LocalDate to,
        PolicyStatus status,
        String currencyCode,
        BuildingType buildingType
) {
}
