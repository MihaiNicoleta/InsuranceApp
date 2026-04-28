package org.example.insuranceapp.repository.policy;


import org.example.insuranceapp.domain.enums.BuildingType;
import org.example.insuranceapp.domain.enums.PolicyReportGroup;
import org.example.insuranceapp.domain.enums.PolicyStatus;
import org.example.insuranceapp.web.dto.reports.PolicyReportRowAgg;

import java.time.LocalDate;
import java.util.List;

public interface PolicyReportRepositoryCustom {
    List<PolicyReportRowAgg> policiesReport(
            PolicyReportGroup group,
            LocalDate from,
            LocalDate to,
            PolicyStatus status,
            String currencyCode,
            BuildingType buildingType
    );
}