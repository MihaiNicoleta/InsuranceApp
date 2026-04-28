package org.example.insuranceapp.mapper;

import org.example.insuranceapp.web.dto.reports.PolicyReportRowAgg;
import org.example.insuranceapp.web.dto.reports.PolicyReportRowDTO;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PolicyReportMapper {

    PolicyReportRowDTO toDto(PolicyReportRowAgg agg);
}