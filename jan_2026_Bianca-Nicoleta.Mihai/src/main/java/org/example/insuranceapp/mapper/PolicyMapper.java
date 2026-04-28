package org.example.insuranceapp.mapper;

import org.example.insuranceapp.domain.policy.Policy;
import org.example.insuranceapp.web.dto.policy.PolicyResponseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PolicyMapper {

    @Mapping(target = "clientId", source = "client.id")
    @Mapping(target = "buildingId", source = "building.id")
    @Mapping(target = "brokerId", source = "broker.id")
    @Mapping(target = "currencyId", source = "currency.id")
    PolicyResponseDTO toDto(Policy entity);
}
