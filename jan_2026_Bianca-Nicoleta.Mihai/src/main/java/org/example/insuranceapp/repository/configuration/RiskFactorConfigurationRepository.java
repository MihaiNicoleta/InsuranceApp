package org.example.insuranceapp.repository.configuration;

import org.example.insuranceapp.domain.configuration.RiskFactorConfiguration;
import org.example.insuranceapp.domain.enums.BuildingType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RiskFactorConfigurationRepository
        extends JpaRepository<RiskFactorConfiguration, Long> {

    @Query("""
            select r
            from RiskFactorConfiguration r
            where r.active = true
              and (
                   (r.level = org.example.insuranceapp.domain.enums.RiskLevel.BUILDING_TYPE
                        and r.buildingType = :buildingType)
                or (r.level = org.example.insuranceapp.domain.enums.RiskLevel.CITY
                        and r.referenceId = :cityId)
                or (r.level = org.example.insuranceapp.domain.enums.RiskLevel.COUNTY
                        and r.referenceId = :countyId)
                or (r.level = org.example.insuranceapp.domain.enums.RiskLevel.COUNTRY
                        and r.referenceId = :countryId)
              )
            """)
    List<RiskFactorConfiguration> findActiveMatching(
            @Param("buildingType") BuildingType buildingType,
            @Param("cityId") Long cityId,
            @Param("countyId") Long countyId,
            @Param("countryId") Long countryId
    );
}
