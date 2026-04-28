package org.example.insuranceapp.mapper;

import org.example.insuranceapp.domain.geography.Country;
import org.example.insuranceapp.web.dto.geography.CountryDTO;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CountryMapper {
    CountryDTO toDto(Country entity);
}