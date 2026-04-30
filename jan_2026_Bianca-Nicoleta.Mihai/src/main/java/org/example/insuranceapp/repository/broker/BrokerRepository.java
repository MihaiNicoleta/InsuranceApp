package org.example.insuranceapp.repository.broker;

import org.example.insuranceapp.domain.Broker;
import org.example.insuranceapp.domain.enums.BrokerStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface BrokerRepository extends JpaRepository<Broker, Long> {

    boolean existsByBrokerCodeIgnoreCase(String brokerCode);

    boolean existsByBrokerCodeIgnoreCaseAndIdNot(String brokerCode, Long id);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    boolean existsByPhone(String phone);

    boolean existsByPhoneAndIdNot(String phone, Long id);

    Optional<Broker> findByEmailIgnoreCase(String email);

    long countBrokerByStatus(BrokerStatus status);

    @Query("""
                select 
                    b.name,
                    count(p.id),
                    coalesce(sum(p.basePremium), 0)
                from Broker b
                left join Policy p 
                    on p.broker = b 
                    and p.status = org.example.insuranceapp.domain.enums.PolicyStatus.ACTIVE
                group by b.name
                order by coalesce(sum(p.basePremium), 0) desc
            """)
    List<Object[]> findTopBrokersRaw(Pageable pageable);
}
