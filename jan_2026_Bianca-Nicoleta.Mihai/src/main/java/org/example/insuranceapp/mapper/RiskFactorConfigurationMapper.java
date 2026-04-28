package org.example.insuranceapp.mapper;

import org.example.insuranceapp.domain.configuration.RiskFactorConfiguration;
import org.example.insuranceapp.web.dto.configuration.RiskFactorConfigurationRequestDTO;
import org.example.insuranceapp.web.dto.configuration.RiskFactorConfigurationResponseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface RiskFactorConfigurationMapper {

    @Mapping(source = "active", target = "active")
    RiskFactorConfigurationResponseDTO toDto(RiskFactorConfiguration entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(source = "active", target = "active")
    RiskFactorConfiguration toEntity(RiskFactorConfigurationRequestDTO request);
}
