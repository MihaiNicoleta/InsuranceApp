package org.example.insuranceapp.service;

import org.example.insuranceapp.web.dto.reports.PolicyReportFilter;
import org.example.insuranceapp.web.dto.reports.PolicyReportRowDTO;

import java.util.List;

public interface IPolicyReportService {
    List<PolicyReportRowDTO> policiesByCountry(PolicyReportFilter filter);

    List<PolicyReportRowDTO> policiesByCounty(PolicyReportFilter filter);

    List<PolicyReportRowDTO> policiesByCity(PolicyReportFilter filter);

    List<PolicyReportRowDTO> policiesByBroker(PolicyReportFilter filter);
}
