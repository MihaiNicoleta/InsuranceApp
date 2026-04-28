package org.example.insuranceapp.repository.currency;

import org.example.insuranceapp.domain.currency.Currency;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;


public interface CurrencyRepository extends JpaRepository<Currency, Long> {
    boolean existsByCodeIgnoreCase(String code);

    Optional<Currency> findByCodeIgnoreCase(String code);
}