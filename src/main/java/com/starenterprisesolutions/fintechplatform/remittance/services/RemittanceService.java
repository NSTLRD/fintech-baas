package com.starenterprisesolutions.fintechplatform.remittance.services;

import com.starenterprisesolutions.fintechplatform.remittance.commands.SendRemittanceCommand;
import com.starenterprisesolutions.fintechplatform.remittance.commands.SendRemittanceCommandHandler;
import com.starenterprisesolutions.fintechplatform.remittance.domain.Beneficiary;
import com.starenterprisesolutions.fintechplatform.remittance.domain.BeneficiaryRepository;
import com.starenterprisesolutions.fintechplatform.remittance.domain.Remittance;
import com.starenterprisesolutions.fintechplatform.remittance.domain.RemittanceRepository;
import com.starenterprisesolutions.fintechplatform.remittance.domain.RemittanceStatus;
import com.starenterprisesolutions.fintechplatform.remittance.dtos.BeneficiaryResponseDto;
import com.starenterprisesolutions.fintechplatform.remittance.dtos.RemittanceResponseDto;
import com.starenterprisesolutions.fintechplatform.remittance.integration.FelixPagoClient;
import com.starenterprisesolutions.fintechplatform.remittance.integration.dtos.FelixPagoWebhookPayload;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class RemittanceService {

    private final RemittanceRepository remittanceRepository;
    private final BeneficiaryRepository beneficiaryRepository;
    private final FelixPagoClient felixPagoClient;
    private final SendRemittanceCommandHandler sendRemittanceCommandHandler;

    public String sendRemittance(SendRemittanceCommand command) {
        log.info("Sending remittance for user: {} to beneficiary: {}",
                command.getUserId(), command.getBeneficiaryId());

        return sendRemittanceCommandHandler.handle(command);
    }

    public Optional<Remittance> findById(String remittanceId) {
        return remittanceRepository.findById(UUID.fromString(remittanceId));
    }

    public RemittanceResponseDto getRemittanceDetails(String userId, String remittanceId) {
        Remittance remittance = remittanceRepository.findById(UUID.fromString(remittanceId))
                .orElseThrow(() -> new IllegalStateException("Remittance not found"));

        if (!remittance.getUserId().toString().equals(userId)) {
            throw new IllegalStateException("Remittance does not belong to user");
        }

        return RemittanceResponseDto.builder()
                .id(remittance.getId().toString())
                .beneficiaryId(remittance.getBeneficiaryId().toString())
                .sourceAmount(remittance.getSourceAmount())
                .sourceCurrency(remittance.getSourceCurrency())
                .destinationAmount(remittance.getDestinationAmount())
                .destinationCurrency(remittance.getDestinationCurrency())
                .exchangeRate(remittance.getExchangeRate())
                .fee(remittance.getFee())
                .status(remittance.getStatus())
                .createdAt(remittance.getCreatedAt())
                .completedAt(remittance.getCompletedAt())
                .build();
    }

    public List<BeneficiaryResponseDto> getBeneficiaries(String userId) {
        List<Beneficiary> beneficiaries = beneficiaryRepository.findByUserIdAndActive(UUID.fromString(userId), true);

        return beneficiaries.stream()
                .map(this::mapToBeneficiaryDto)
                .collect(Collectors.toList());
    }

    private BeneficiaryResponseDto mapToBeneficiaryDto(Beneficiary beneficiary) {
        return BeneficiaryResponseDto.builder()
                .id(beneficiary.getId().toString())
                .firstName(beneficiary.getFirstName())
                .lastName(beneficiary.getLastName())
                .country(beneficiary.getCountry())
                .payoutMethod(beneficiary.getPayoutMethod())
                .active(beneficiary.getActive())
                .createdAt(beneficiary.getCreatedAt())
                .build();
    }

    @Transactional
    public void processWebhookNotifications(FelixPagoWebhookPayload payload) {
        log.info("Processing webhook notifications for provider: {}", payload.getProviderId());

        payload.getNotifications().forEach(notification -> {
            String externalTransactionId = notification.getTransaction().getExternalTransactionId();

            Optional<Remittance> remittanceOpt = remittanceRepository
                    .findByFelixTransactionId(externalTransactionId);

            if (remittanceOpt.isPresent()) {
                Remittance remittance = remittanceOpt.get();

                notification.getDeltas().forEach(delta -> {
                    updateRemittanceStatus(remittance, delta.getNewStatus());
                    log.info("Updated remittance {} status from {} to {}",
                            remittance.getId(), delta.getOldStatus(), delta.getNewStatus());
                });

                remittanceRepository.save(remittance);
            } else {
                log.warn("Remittance not found for external transaction ID: {}", externalTransactionId);
            }
        });
    }

    private void updateRemittanceStatus(Remittance remittance, String newStatus) {
        switch (newStatus.toLowerCase()) {
            case "pending" -> remittance.setStatus(RemittanceStatus.STARTED);
            case "processing" -> remittance.setStatus(RemittanceStatus.IN_PROGRESS);
            case "completed" -> {
                remittance.setStatus(RemittanceStatus.COMPLETED);
                if (remittance.getCompletedAt() == null) {
                    remittance.setCompletedAt(java.time.LocalDateTime.now());
                }
            }
            case "failed" -> remittance.setStatus(RemittanceStatus.FAILED);
            case "cancelled" -> remittance.setStatus(RemittanceStatus.CANCELLED);
            default -> log.warn("Unknown status received: {}", newStatus);
        }
    }
}