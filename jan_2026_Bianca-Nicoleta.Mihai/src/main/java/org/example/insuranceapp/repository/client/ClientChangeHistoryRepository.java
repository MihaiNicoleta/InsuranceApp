package org.example.insuranceapp.repository.client;

import org.example.insuranceapp.domain.client.ClientChangeHistory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClientChangeHistoryRepository extends JpaRepository<ClientChangeHistory, Long> {
    boolean existsByClientId(Long clientId);
}