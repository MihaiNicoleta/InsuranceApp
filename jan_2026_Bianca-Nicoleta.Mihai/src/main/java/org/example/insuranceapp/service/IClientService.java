package org.example.insuranceapp.service;

import org.example.insuranceapp.web.dto.client.ClientIdentityPatchRequestDTO;
import org.example.insuranceapp.web.dto.client.ClientRequestDTO;
import org.example.insuranceapp.web.dto.client.ClientResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IClientService {

    ClientResponseDTO createClient(ClientRequestDTO request);

    ClientResponseDTO updateClient(Long clientId, ClientRequestDTO request);

    ClientResponseDTO getClient(Long clientId);

    Page<ClientResponseDTO> searchClients(String name, String identifier, Pageable pageable);

    ClientResponseDTO patchIdentity(Long clientId, ClientIdentityPatchRequestDTO request, String changedBy);

}