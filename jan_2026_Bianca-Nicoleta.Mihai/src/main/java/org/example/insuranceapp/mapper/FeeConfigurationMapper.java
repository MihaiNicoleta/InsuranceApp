package org.example.insuranceapp.mapper;


import org.example.insuranceapp.domain.configuration.FeeConfiguration;
import org.example.insuranceapp.web.dto.configuration.FeeConfigurationRequestDTO;
import org.example.insuranceapp.web.dto.configuration.FeeConfigurationResponseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface FeeConfigurationMapper {

    FeeConfigurationResponseDTO toDto(FeeConfiguration entity);

    @Mapping(target = "id", ignore = true)
    FeeConfiguration toEntity(FeeConfigurationRequestDTO request);
}
