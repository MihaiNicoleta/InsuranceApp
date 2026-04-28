package org.example.insuranceapp.mapper;

import org.example.insuranceapp.domain.Broker;
import org.example.insuranceapp.web.dto.broker.BrokerRequestDTO;
import org.example.insuranceapp.web.dto.broker.BrokerResponseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface BrokerMapper {

    BrokerResponseDTO toDto(Broker entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Broker toEntity(BrokerRequestDTO request);
}
