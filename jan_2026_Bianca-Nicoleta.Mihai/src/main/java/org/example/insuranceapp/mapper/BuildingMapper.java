package org.example.insuranceapp.mapper;

import org.example.insuranceapp.domain.building.Building;
import org.example.insuranceapp.domain.geography.City;
import org.example.insuranceapp.domain.client.Client;
import org.example.insuranceapp.web.dto.building.BuildingRequestDTO;
import org.example.insuranceapp.web.dto.building.BuildingResponseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface BuildingMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "owner", source = "owner")
    @Mapping(target = "city", source = "city")
    @Mapping(target = "floors", expression = "java(dto.floors() == null ? 0 : dto.floors())")
    Building toEntity(BuildingRequestDTO dto, Client owner, City city);

    @Mapping(target = "ownerClientId", source = "owner.id")
    @Mapping(target = "cityId", source = "city.id")
    @Mapping(target = "cityName", source = "city.name")
    @Mapping(target = "countyId", source = "city.county.id")
    @Mapping(target = "countyName", source = "city.county.name")
    @Mapping(target = "countryId", source = "city.county.country.id")
    @Mapping(target = "countryName", source = "city.county.country.name")
    BuildingResponseDTO toDto(Building entity);
}