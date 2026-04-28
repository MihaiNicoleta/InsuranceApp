package org.example.insuranceapp.repository.client;

import org.example.insuranceapp.domain.client.Client;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ClientRepository extends JpaRepository<Client, Long> {
    boolean existsByIdentifier(String identifier);

    Optional<Client> findByIdentifier(String identifier);

    Page<Client> findByNameContainingIgnoreCase(String name, Pageable pageable);

    Optional<Client> findByIdentifierAndNameContainingIgnoreCase(String identifier, String name);

    boolean existsByPhoneAndIdNot(String phone, Long id);


    boolean existsByEmailIgnoreCase(String email);

    boolean existsByPhone(String phone);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long clientId);

    long count();

    List<Client> findTop5ByOrderByIdDesc();
}
