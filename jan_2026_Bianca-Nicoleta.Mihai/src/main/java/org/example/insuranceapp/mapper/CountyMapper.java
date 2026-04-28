package org.example.insuranceapp.mapper;

import org.example.insuranceapp.domain.geography.County;
import org.example.insuranceapp.web.dto.geography.CountyDTO;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CountyMapper {
    CountyDTO toDto(County county);
}
