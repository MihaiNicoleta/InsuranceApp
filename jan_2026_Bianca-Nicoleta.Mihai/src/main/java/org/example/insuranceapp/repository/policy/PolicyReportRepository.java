package org.example.insuranceapp.repository.policy;

import org.example.insuranceapp.domain.policy.Policy;
import org.springframework.data.repository.Repository;

public interface PolicyReportRepository extends Repository<Policy, Long>, PolicyReportRepositoryCustom {
   /* @Query("""
                select
                    cntry.id as groupKey,
                    cntry.name as groupLabel,
                    cur.code as currencyCode,
                    count(p.id) as policyCount,
                    coalesce(sum(p.finalPremium), 0.0) as totalFinalPremium,
                    coalesce(sum(p.finalPremium * cur.exchangeRateToBase), 0.0) as totalFinalPremiumInBaseCurrency
                from Policy p
                join p.currency cur
                join p.building b
                join b.city cty
                join cty.county cnty
                join cnty.country cntry
                where p.startDate between :from and :to
                  and (:status is null or p.status = :status)
                  and (:currencyCode is null or cur.code = :currencyCode)
                  and (:buildingType is null or b.buildingType = :buildingType)
                group by cntry.id, cntry.name, cur.code
                order by cntry.name asc, cur.code asc
            """)
    List<PolicyReportRowView> policiesByCountry(
            @Param("from") LocalDate from,
            @Param("to") LocalDate to,
            @Param("status") PolicyStatus status,
            @Param("currencyCode") String currencyCode,
            @Param("buildingType") BuildingType buildingType
    );
*/
}