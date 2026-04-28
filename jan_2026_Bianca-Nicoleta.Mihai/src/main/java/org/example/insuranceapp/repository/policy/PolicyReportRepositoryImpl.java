package org.example.insuranceapp.repository.policy;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.*;
import org.example.insuranceapp.domain.enums.BuildingType;
import org.example.insuranceapp.domain.enums.PolicyReportGroup;
import org.example.insuranceapp.domain.enums.PolicyStatus;
import org.example.insuranceapp.domain.policy.Policy;
import org.example.insuranceapp.web.dto.reports.PolicyReportRowAgg;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Repository
public class PolicyReportRepositoryImpl implements PolicyReportRepositoryCustom {

    @PersistenceContext
    private EntityManager em;

    @Override
    public List<PolicyReportRowAgg> policiesReport(
            PolicyReportGroup group,
            LocalDate from,
            LocalDate to,
            PolicyStatus status,
            String currencyCode,
            BuildingType buildingType
    ) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<PolicyReportRowAgg> cq = cb.createQuery(PolicyReportRowAgg.class);

        Root<Policy> p = cq.from(Policy.class);

        Join<Object, Object> cur = p.join("currency", JoinType.INNER);
        Join<Object, Object> b = p.join("building", JoinType.INNER);

        Expression<Long> groupKeyExp;
        Expression<String> groupLabelExp;
        List<Order> orderBy;

        // joins variabile + group key/label
        switch (group) {
            case COUNTRY -> {
                Join<Object, Object> cty = b.join("city", JoinType.INNER);
                Join<Object, Object> cnty = cty.join("county", JoinType.INNER);
                Join<Object, Object> cntry = cnty.join("country", JoinType.INNER);
                groupKeyExp = cntry.get("id");
                groupLabelExp = cntry.get("name");
                orderBy = List.of(cb.asc(cntry.get("name")), cb.asc(cur.get("code")));
            }
            case COUNTY -> {
                Join<Object, Object> cty = b.join("city", JoinType.INNER);
                Join<Object, Object> cnty = cty.join("county", JoinType.INNER);
                groupKeyExp = cnty.get("id");
                groupLabelExp = cnty.get("name");
                orderBy = List.of(cb.asc(cnty.get("name")), cb.asc(cur.get("code")));
            }
            case CITY -> {
                Join<Object, Object> cty = b.join("city", JoinType.INNER);
                groupKeyExp = cty.get("id");
                groupLabelExp = cty.get("name");
                orderBy = List.of(cb.asc(cty.get("name")), cb.asc(cur.get("code")));
            }
            case BROKER -> {
                Join<Object, Object> br = p.join("broker", JoinType.INNER);
                groupKeyExp = br.get("id");
                groupLabelExp = cb.concat(cb.concat(br.get("brokerCode"), " - "), br.get("name"));
                orderBy = List.of(cb.asc(br.get("brokerCode")), cb.asc(cur.get("code")));
            }
            default -> throw new IllegalArgumentException("Unsupported group: " + group);
        }

        // aggregates
        Expression<Long> policyCount = cb.count(p.get("id"));
        Expression<BigDecimal> sumFinal = cb.coalesce(cb.sum(p.get("finalPremium")), BigDecimal.ZERO);

        // premium * exchangeRateToBase
        Expression<BigDecimal> sumFinalInBase = cb.coalesce(
                cb.sum(cb.prod(p.get("finalPremium"), cur.get("exchangeRateToBase"))),
                BigDecimal.ZERO
        );

        // predicates
        List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.between(p.get("startDate"), from, to));

        if (status != null) predicates.add(cb.equal(p.get("status"), status));
        if (currencyCode != null) predicates.add(cb.equal(cur.get("code"), currencyCode));
        if (buildingType != null) predicates.add(cb.equal(b.get("buildingType"), buildingType));

        cq.select(cb.construct(
                PolicyReportRowAgg.class,
                groupKeyExp,
                groupLabelExp,
                cur.get("code"),
                policyCount,
                sumFinal,
                sumFinalInBase
        ));

        cq.where(predicates.toArray(new Predicate[0]));
        cq.groupBy(groupKeyExp, groupLabelExp, cur.get("code"));
        cq.orderBy(orderBy);

        return em.createQuery(cq).getResultList();
    }
}