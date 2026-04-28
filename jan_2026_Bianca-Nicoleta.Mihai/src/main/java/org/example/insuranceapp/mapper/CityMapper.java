package org.example.insuranceapp.mapper;

import org.example.insuranceapp.domain.geography.City;
import org.example.insuranceapp.web.dto.geography.CityDTO;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CityMapper {
    CityDTO toDto(City city);
}