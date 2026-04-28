package org.example.insuranceapp.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.insuranceapp.domain.enums.PolicyReportGroup;
import org.example.insuranceapp.error.BusinessException;
import org.example.insuranceapp.error.ErrorCode;
import org.example.insuranceapp.error.ErrorModel;
import org.example.insuranceapp.mapper.PolicyReportMapper;
import org.example.insuranceapp.repository.policy.PolicyReportRepository;
import org.example.insuranceapp.service.IPolicyReportService;
import org.example.insuranceapp.web.dto.reports.PolicyReportFilter;
import org.example.insuranceapp.web.dto.reports.PolicyReportRowDTO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PolicyReportService implements IPolicyReportService {

    private final PolicyReportRepository reportRepository;
    private final PolicyReportMapper reportMapper;


    @Override
    public List<PolicyReportRowDTO> policiesByCountry(PolicyReportFilter filter) {
        return policiesByGroup(filter, PolicyReportGroup.COUNTRY);
    }

    @Override
    public List<PolicyReportRowDTO> policiesByCounty(PolicyReportFilter filter) {
        return policiesByGroup(filter, PolicyReportGroup.COUNTY);
    }

    @Override
    public List<PolicyReportRowDTO> policiesByCity(PolicyReportFilter filter) {
        return policiesByGroup(filter, PolicyReportGroup.CITY);
    }

    @Override
    public List<PolicyReportRowDTO> policiesByBroker(PolicyReportFilter filter) {
        return policiesByGroup(filter, PolicyReportGroup.BROKER);
    }

    private List<PolicyReportRowDTO> policiesByGroup(
            PolicyReportFilter filter,
            PolicyReportGroup group
    ) {
        validate(filter);

        String currency = normalizeCurrency(filter.currencyCode());

        return reportRepository.policiesReport(
                        group,
                        filter.from(),
                        filter.to(),
                        filter.status(),
                        currency,
                        filter.buildingType()
                )
                .stream()
                .map(reportMapper::toDto)
                .toList();
    }

    private void validate(PolicyReportFilter f) {
        LocalDate from = f.from();
        LocalDate to = f.to();

        if (from == null || to == null || from.isAfter(to)) {
            throw new BusinessException(
                    List.of(new ErrorModel(ErrorCode.INVALID_DATE_RANGE))
            );
        }
    }

    private String normalizeCurrency(String c) {
        if (c == null) return null;
        String t = c.trim().toUpperCase();
        return t.isBlank() ? null : t;
    }
}