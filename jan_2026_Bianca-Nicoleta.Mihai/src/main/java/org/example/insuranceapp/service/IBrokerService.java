package org.example.insuranceapp.service;

import org.example.insuranceapp.web.dto.broker.BrokerCreateRequestDTO;
import org.example.insuranceapp.web.dto.broker.BrokerResponseDTO;
import org.example.insuranceapp.web.dto.broker.BrokerUpdateRequestDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IBrokerService {

    BrokerResponseDTO createBroker(BrokerCreateRequestDTO request);

    BrokerResponseDTO updateBroker(Long id, BrokerUpdateRequestDTO request);

    BrokerResponseDTO getBroker(Long id);

    Page<BrokerResponseDTO> listBrokers(Pageable pageable);

    BrokerResponseDTO activateBroker(Long id);

    BrokerResponseDTO deactivateBroker(Long id);
}