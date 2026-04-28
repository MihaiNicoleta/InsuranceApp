package org.example.insuranceapp.repository.broker;

import org.example.insuranceapp.domain.Broker;
import org.springframework.data.jpa.repository.JpaRepository;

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

}
