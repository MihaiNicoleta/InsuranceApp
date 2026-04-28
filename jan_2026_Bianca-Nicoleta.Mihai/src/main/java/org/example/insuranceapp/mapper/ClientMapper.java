package org.example.insuranceapp.mapper;

import org.example.insuranceapp.domain.client.Client;
import org.example.insuranceapp.web.dto.client.ClientRequestDTO;
import org.example.insuranceapp.web.dto.client.ClientResponseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ClientMapper {

    ClientResponseDTO toDto(Client entity);

    @Mapping(target = "id", ignore = true)
    Client toEntity(ClientRequestDTO request);
}
