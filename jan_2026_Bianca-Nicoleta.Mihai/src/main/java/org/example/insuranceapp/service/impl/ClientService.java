package org.example.insuranceapp.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.insuranceapp.domain.client.Client;
import org.example.insuranceapp.domain.client.ClientChangeHistory;
import org.example.insuranceapp.domain.enums.ClientType;
import org.example.insuranceapp.error.BusinessException;
import org.example.insuranceapp.error.ErrorCode;
import org.example.insuranceapp.error.ErrorModel;
import org.example.insuranceapp.mapper.ClientMapper;
import org.example.insuranceapp.repository.client.ClientChangeHistoryRepository;
import org.example.insuranceapp.repository.client.ClientRepository;
import org.example.insuranceapp.service.IClientService;
import org.example.insuranceapp.web.dto.client.ClientIdentityPatchRequestDTO;
import org.example.insuranceapp.web.dto.client.ClientRequestDTO;
import org.example.insuranceapp.web.dto.client.ClientResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ClientService implements IClientService {

    private final ClientRepository clientRepository;
    private final ClientMapper clientMapper;
    private final ClientChangeHistoryRepository clientChangeHistoryRepository;

    // ================= CREATE =================
    @Override
    public ClientResponseDTO createClient(ClientRequestDTO request) {
        String normalizedIdentifier = normalizeIdentifier(request.identifier());

        validateCreate(request, normalizedIdentifier);

        Client client = clientMapper.toEntity(request);
        client.setIdentifier(normalizedIdentifier);

        Client saved = clientRepository.save(client);
        log.info("Client created: id={}, type={}, identifier={}", saved.getId(),
                saved.getClientType(),
                maskIdentifier(saved.getIdentifier())
        );
        return clientMapper.toDto(saved);
    }

    // ================= UPDATE =================
    @Override
    public ClientResponseDTO updateClient(Long clientId, ClientRequestDTO request) {
        Client existing = getClientEntity(clientId);

        // identifier cannot be changed with PUT
        if (request.identifier() != null && !request.identifier().equals(existing.getIdentifier())) {
            throw new BusinessException(List.of(new ErrorModel(ErrorCode.IDENTIFIER_CANNOT_BE_CHANGED)));
        }

        validateUpdate(clientId, request);

        existing.setName(request.name());
        existing.setEmail(request.email());
        existing.setPhone(request.phone());
        existing.setAddressLine(request.addressLine());

        Client saved = clientRepository.save(existing);
        log.info("Client updated: id={}, name={}, email={}, phone={}", saved.getId(), saved.getName(),
                saved.getEmail(),
                saved.getPhone()
        );
        return clientMapper.toDto(saved);
    }

    // ================= GET BY ID =================
    @Override
    @Transactional(readOnly = true)
    public ClientResponseDTO getClient(Long clientId) {
        Client client = getClientEntity(clientId);
        return clientMapper.toDto(client);
    }

    // ================= SEARCH =================
    @Override
    @Transactional(readOnly = true)
    public Page<ClientResponseDTO> searchClients(String name, String identifier, Pageable pageable) {
        String safeName = name == null ? "" : name.trim();

        if (identifier != null && !identifier.isBlank()) {
            if (!safeName.isBlank()) {
                Client client = clientRepository
                        .findByIdentifierAndNameContainingIgnoreCase(identifier, safeName)
                        .orElseThrow(() -> new BusinessException(
                                List.of(new ErrorModel(ErrorCode.CLIENT_NOT_FOUND))
                        ));

                return new PageImpl<>(List.of(clientMapper.toDto(client)), pageable, 1);
            }

            Client client = clientRepository.findByIdentifier(identifier)
                    .orElseThrow(() -> new BusinessException(
                            List.of(new ErrorModel(ErrorCode.CLIENT_NOT_FOUND))
                    ));

            return new PageImpl<>(List.of(clientMapper.toDto(client)), pageable, 1);
        }

        return clientRepository.findByNameContainingIgnoreCase(safeName, pageable)
                .map(clientMapper::toDto);
    }

    // ================= PATCH identity =================
    @Override
    public ClientResponseDTO patchIdentity(Long clientId, ClientIdentityPatchRequestDTO request, String changedBy) {
        Client client = getClientEntity(clientId);

        ClientType oldType = client.getClientType();
        String oldIdentifier = client.getIdentifier(); // keep the old values

        ClientType newType = request.clientType();
        String newIdentifier = normalizeIdentifier(request.identifier());
        String reason = request.reason().trim();
        String changedByNormalized = normalizeChangedBy(changedBy);

        validateIdentifierForType(newType, newIdentifier);

        if (!newIdentifier.equals(oldIdentifier) && clientRepository.existsByIdentifier(newIdentifier)) {
            throw new BusinessException(List.of(new ErrorModel(ErrorCode.CLIENT_IDENTIFIER_ALREADY_EXISTS)));
        }

        boolean typeChanged = !newType.equals(oldType);
        boolean identifierChanged = !newIdentifier.equals(oldIdentifier);

        if (typeChanged && !identifierChanged) {
            throw new BusinessException(List.of(new ErrorModel(ErrorCode.IDENTITY_TYPE_CHANGE_REQUIRES_IDENTIFIER_CHANGE)));
        }

        if (!typeChanged && !identifierChanged) {
            log.info("Client identity patch called but no changes detected: id={}", clientId);
            return clientMapper.toDto(client);
        }

        client.setClientType(newType);
        client.setIdentifier(newIdentifier);
        Client saved = clientRepository.save(client);

        if (typeChanged) {
            saveHistory(clientId, ClientChangeHistory.Field.CLIENT_TYPE,
                    oldType.name(), newType.name(), reason, changedByNormalized);
        }
        saveHistory(clientId, ClientChangeHistory.Field.IDENTIFICATION_NUMBER, oldIdentifier, newIdentifier, reason, changedByNormalized);

        log.info(
                "Client identity patched: id={}, oldType={}, newType={}, oldIdentifier={}, newIdentifier={}, changedBy={}",
                clientId,
                oldType,
                newType,
                maskIdentifier(oldIdentifier),
                maskIdentifier(newIdentifier),
                changedByNormalized
        );
        return clientMapper.toDto(saved);
    }

    // ================= HELPERS =================

    private void validateCreate(ClientRequestDTO request, String normalizedIdentifier) {
        List<ErrorModel> errors = new ArrayList<>();

        // compatibility type + identifier
        try {
            validateIdentifierForType(request.clientType(), normalizedIdentifier);
        } catch (BusinessException be) {
            errors.addAll(be.getErrors());
        }

        // identifier unique
        if (clientRepository.existsByIdentifier(normalizedIdentifier)) {
            errors.add(new ErrorModel(ErrorCode.CLIENT_IDENTIFIER_ALREADY_EXISTS));
        }

        // email unique
        String email = request.email() == null ? null : request.email().trim();
        if (email != null && clientRepository.existsByEmailIgnoreCase(email)) {
            errors.add(new ErrorModel(ErrorCode.CLIENT_EMAIL_ALREADY_EXISTS));
        }

        // phone unique
        String phone = request.phone() == null ? null : request.phone().trim();
        if (phone != null && clientRepository.existsByPhone(phone)) {
            errors.add(new ErrorModel(ErrorCode.CLIENT_PHONE_ALREADY_EXISTS));
        }

        if (!errors.isEmpty()) {
            throw new BusinessException(errors);
        }
    }

    private void validateUpdate(Long clientId, ClientRequestDTO request) {
        List<ErrorModel> errors = new ArrayList<>();

        String email = request.email() == null ? null : request.email().trim();
        if (email != null && clientRepository.existsByEmailIgnoreCaseAndIdNot(email, clientId)) {
            errors.add(new ErrorModel(ErrorCode.CLIENT_EMAIL_ALREADY_EXISTS));
        }

        String phone = request.phone() == null ? null : request.phone().trim();
        if (phone != null && clientRepository.existsByPhoneAndIdNot(phone, clientId)) {
            errors.add(new ErrorModel(ErrorCode.CLIENT_PHONE_ALREADY_EXISTS));
        }

        if (!errors.isEmpty()) {
            throw new BusinessException(errors);
        }
    }

    private void saveHistory(Long clientId,
                             ClientChangeHistory.Field field,
                             String oldValue,
                             String newValue,
                             String reason,
                             String changedBy) {
        ClientChangeHistory h = new ClientChangeHistory();
        h.setClientId(clientId);
        h.setField(field);
        h.setOldValue(oldValue);
        h.setNewValue(newValue);
        h.setReason(reason);
        h.setChangedBy(changedBy);
        clientChangeHistoryRepository.save(h);
    }

    private String normalizeIdentifier(String id) {
        return id == null ? "" : id.trim().toUpperCase();
    }

    private String normalizeChangedBy(String changedBy) {
        return (changedBy == null || changedBy.isBlank()) ? "system" : changedBy.trim();
    }

    private void validateIdentifierForType(ClientType type, String identifier) {

        // null/blank invalid idetifier
        if (identifier == null || identifier.isBlank()) {
            throw new BusinessException(
                    List.of(new ErrorModel(ErrorCode.INVALID_IDENTIFIER_FOR_CLIENT_TYPE))
            );
        }
        if (type == ClientType.INDIVIDUAL) {

            // if it s not numeric
            if (!identifier.matches("\\d+")) {
                throw new BusinessException(
                        List.of(new ErrorModel(ErrorCode.INVALID_IDENTIFIER_FOR_CLIENT_TYPE))
                );
            }

            // it s numeric but doesn't have 13 nr
            if (identifier.length() != 13) {
                throw new BusinessException(
                        List.of(new ErrorModel(ErrorCode.INVALID_CNP_LENGTH))
                );
            }

        } else {
            // for COMPANY starts with ro or nr
            if (!identifier.matches("(RO)?\\d+")) {
                throw new BusinessException(
                        List.of(new ErrorModel(ErrorCode.INVALID_IDENTIFIER_FOR_CLIENT_TYPE))
                );
            }
        }
    }


    private Client getClientEntity(Long clientId) {
        return clientRepository.findById(clientId)
                .orElseThrow(() -> new BusinessException(
                        List.of(new ErrorModel(ErrorCode.CLIENT_NOT_FOUND))
                ));
    }

    private String maskIdentifier(String identifier) {
        if (identifier == null) {
            log.warn("maskIdentifier called with null identifier");
            return "****";
        }
        if (identifier.length() < 4) {
            return "****";
        }
        return "****" + identifier.substring(identifier.length() - 4);
    }

}
