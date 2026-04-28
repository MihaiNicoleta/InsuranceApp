package org.example.insuranceapp.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.insuranceapp.domain.Broker;
import org.example.insuranceapp.domain.UserAccount;
import org.example.insuranceapp.domain.enums.BrokerStatus;
import org.example.insuranceapp.domain.enums.UserRole;
import org.example.insuranceapp.error.BusinessException;
import org.example.insuranceapp.error.ErrorCode;
import org.example.insuranceapp.error.ErrorModel;
import org.example.insuranceapp.mapper.BrokerMapper;
import org.example.insuranceapp.repository.broker.BrokerRepository;
import org.example.insuranceapp.repository.user.UserAccountRepository;
import org.example.insuranceapp.service.IBrokerService;
import org.example.insuranceapp.web.dto.broker.BrokerCreateRequestDTO;
import org.example.insuranceapp.web.dto.broker.BrokerResponseDTO;
import org.example.insuranceapp.web.dto.broker.BrokerUpdateRequestDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class BrokerService implements IBrokerService {

    private final BrokerRepository brokerRepository;
    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;
    private final BrokerMapper brokerMapper;

    @Override
    public BrokerResponseDTO createBroker(BrokerCreateRequestDTO request) {
        BrokerCreateRequestDTO normalized = normalizeCreate(request);
        validateCreate(normalized);

        Broker broker = new Broker();
        broker.setBrokerCode(normalized.brokerCode());
        broker.setName(normalized.name());
        broker.setEmail(normalized.email());
        broker.setPhone(normalized.phone());
        broker.setStatus(normalized.status());
        broker.setCommissionPercentage(normalized.commissionPercentage());

        Broker saved = brokerRepository.save(broker);

        UserAccount userAccount = new UserAccount();
        userAccount.setEmail(saved.getEmail().trim().toLowerCase());
        userAccount.setPasswordHash(passwordEncoder.encode(normalized.password()));
        userAccount.setRole(UserRole.BROKER);
        userAccount.setEnabled(saved.getStatus() == BrokerStatus.ACTIVE);
        userAccount.setBroker(saved);
        userAccount.setAdministrator(null);

        userAccountRepository.save(userAccount);

        log.info("Broker created with user account: id={}, code={}, email={}, phone={}",
                saved.getId(), saved.getBrokerCode(), saved.getEmail(), saved.getPhone());

        return brokerMapper.toDto(saved);
    }

    @Override
    public BrokerResponseDTO updateBroker(Long id, BrokerUpdateRequestDTO request) {
        Broker existing = getBrokerEntity(id);

        BrokerUpdateRequestDTO normalized = normalizeUpdate(request);
        validateUpdate(id, normalized);

        existing.setBrokerCode(normalized.brokerCode());
        existing.setName(normalized.name());
        existing.setEmail(normalized.email());
        existing.setPhone(normalized.phone());
        existing.setStatus(normalized.status());
        existing.setCommissionPercentage(normalized.commissionPercentage());

        Broker saved = brokerRepository.save(existing);

        syncUserAccount(saved);

        log.info("Broker updated: id={}, code={}, status={}, email={}, phone={}",
                saved.getId(), saved.getBrokerCode(), saved.getStatus(), saved.getEmail(), saved.getPhone());

        return brokerMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public BrokerResponseDTO getBroker(Long id) {
        return brokerMapper.toDto(getBrokerEntity(id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BrokerResponseDTO> listBrokers(Pageable pageable) {
        return brokerRepository.findAll(pageable).map(brokerMapper::toDto);
    }

    @Override
    public BrokerResponseDTO activateBroker(Long id) {
        Broker broker = getBrokerEntity(id);

        if (broker.getStatus() == BrokerStatus.ACTIVE) {
            throw new BusinessException(List.of(new ErrorModel(ErrorCode.BROKER_ALREADY_ACTIVE)));
        }

        broker.setStatus(BrokerStatus.ACTIVE);
        Broker saved = brokerRepository.save(broker);

        syncUserAccount(saved);

        log.info("Broker activated: id={}, code={}", saved.getId(), saved.getBrokerCode());
        return brokerMapper.toDto(saved);
    }

    @Override
    public BrokerResponseDTO deactivateBroker(Long id) {
        Broker broker = getBrokerEntity(id);

        if (broker.getStatus() == BrokerStatus.INACTIVE) {
            throw new BusinessException(List.of(new ErrorModel(ErrorCode.BROKER_ALREADY_INACTIVE)));
        }

        broker.setStatus(BrokerStatus.INACTIVE);
        Broker saved = brokerRepository.save(broker);

        syncUserAccount(saved);

        log.info("Broker deactivated: id={}, code={}", saved.getId(), saved.getBrokerCode());
        return brokerMapper.toDto(saved);
    }

    private void syncUserAccount(Broker broker) {
        UserAccount userAccount = broker.getUserAccount();

        if (userAccount == null) {
            return;
        }

        userAccount.setEmail(broker.getEmail().trim().toLowerCase());
        userAccount.setEnabled(broker.getStatus() == BrokerStatus.ACTIVE);

        userAccountRepository.save(userAccount);
    }

    private void validateCreate(BrokerCreateRequestDTO request) {
        List<ErrorModel> errors = new ArrayList<>();

        if (brokerRepository.existsByBrokerCodeIgnoreCase(request.brokerCode())) {
            errors.add(new ErrorModel(ErrorCode.BROKER_CODE_ALREADY_EXISTS));
        }

        if (brokerRepository.existsByEmailIgnoreCase(request.email())) {
            errors.add(new ErrorModel(ErrorCode.BROKER_EMAIL_ALREADY_EXISTS));
        }

        if (brokerRepository.existsByPhone(request.phone())) {
            errors.add(new ErrorModel(ErrorCode.BROKER_PHONE_ALREADY_EXISTS));
        }

        if (userAccountRepository.existsByEmailIgnoreCase(request.email())) {
            errors.add(new ErrorModel(ErrorCode.BROKER_EMAIL_ALREADY_EXISTS));
        }

        if (!errors.isEmpty()) {
            throw new BusinessException(errors);
        }
    }

    private void validateUpdate(Long id, BrokerUpdateRequestDTO request) {
        List<ErrorModel> errors = new ArrayList<>();

        if (brokerRepository.existsByBrokerCodeIgnoreCaseAndIdNot(request.brokerCode(), id)) {
            errors.add(new ErrorModel(ErrorCode.BROKER_CODE_ALREADY_EXISTS));
        }

        if (brokerRepository.existsByEmailIgnoreCaseAndIdNot(request.email(), id)) {
            errors.add(new ErrorModel(ErrorCode.BROKER_EMAIL_ALREADY_EXISTS));
        }

        if (brokerRepository.existsByPhoneAndIdNot(request.phone(), id)) {
            errors.add(new ErrorModel(ErrorCode.BROKER_PHONE_ALREADY_EXISTS));
        }

        if (!errors.isEmpty()) {
            throw new BusinessException(errors);
        }
    }

    private Broker getBrokerEntity(Long id) {
        return brokerRepository.findById(id)
                .orElseThrow(() -> new BusinessException(
                        List.of(new ErrorModel(ErrorCode.BROKER_NOT_FOUND))
                ));
    }

    private BrokerCreateRequestDTO normalizeCreate(BrokerCreateRequestDTO request) {
        String code = request.brokerCode() == null ? null : request.brokerCode().trim().toUpperCase();
        String name = request.name() == null ? null : request.name().trim();
        String email = request.email() == null ? null : request.email().trim().toLowerCase();
        String phone = request.phone() == null ? null : request.phone().trim();
        String password = request.password() == null ? null : request.password().trim();

        return new BrokerCreateRequestDTO(
                code,
                name,
                email,
                phone,
                request.status(),
                request.commissionPercentage(),
                password
        );
    }

    private BrokerUpdateRequestDTO normalizeUpdate(BrokerUpdateRequestDTO request) {
        String code = request.brokerCode() == null ? null : request.brokerCode().trim().toUpperCase();
        String name = request.name() == null ? null : request.name().trim();
        String email = request.email() == null ? null : request.email().trim().toLowerCase();
        String phone = request.phone() == null ? null : request.phone().trim();

        return new BrokerUpdateRequestDTO(
                code,
                name,
                email,
                phone,
                request.status(),
                request.commissionPercentage()
        );
    }
}