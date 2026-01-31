package com.starenterprisesolutions.fintechplatform.remittance.commands;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.starenterprisesolutions.fintechplatform.remittance.domain.*;
import com.starenterprisesolutions.fintechplatform.remittance.integration.FelixPagoClient;
import com.starenterprisesolutions.fintechplatform.remittance.integration.dtos.FelixPagoSendRequest;
import com.starenterprisesolutions.fintechplatform.remittance.integration.dtos.FelixPagoTransactionResponse;
import com.starenterprisesolutions.fintechplatform.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class SendRemittanceCommandHandler {

    private final RemittanceRepository remittanceRepository;
    private final BeneficiaryRepository beneficiaryRepository;
    private final FelixPagoClient felixPagoClient;
    private final ObjectMapper objectMapper;
    
    @Transactional
    public String handle(SendRemittanceCommand command) {
        log.info("Processing remittance for user: {} to beneficiary: {}", 
            command.getUserId(), command.getBeneficiaryId());
        
        // 1. Validate beneficiary exists and belongs to user
        Beneficiary beneficiary = beneficiaryRepository.findById(UUID.fromString(command.getBeneficiaryId()))
            .orElseThrow(() -> new ResourceNotFoundException("Beneficiary not found"));
        
        if (!beneficiary.getUserId().toString().equals(command.getUserId())) {
            throw new IllegalArgumentException("Beneficiary does not belong to user");
        }
        
        // 2. Generate external transaction ID
        String externalTxId = generateExternalTransactionId(command.getUserId());
        
        // 3. Parse beneficiary details
        BeneficiaryDetails details = parseBeneficiaryDetails(beneficiary.getAccountDetails());
        
        // 4. Create Felix Pago request
        FelixPagoSendRequest felixRequest = FelixPagoSendRequest.builder()
            .amount(command.getSourceAmount())
            .currency(command.getSourceCurrency())
            .beneficiaryName(beneficiary.getFirstName())
            .beneficiaryMiddleName(null)
            .beneficiaryLastname(beneficiary.getLastName())
            .beneficiarySecondLastname(null)
            .country(beneficiary.getCountry())
            .city(details.getCity())
            .state(details.getState())
            .externalTransactionId(externalTxId)
            .accountIdentifierType(mapPayoutMethodToAccountType(beneficiary.getPayoutMethod()))
            .bankCode(details.getBankCode())
            .accountIdentifierNumber(details.getAccountNumber())
            .accountType(details.getAccountType())
            .beneficiaryIdentifier(details.getBeneficiaryIdentifier())
            .beneficiaryIdentifierType(details.getBeneficiaryIdentifierType())
            .beneficiaryPhoneNumber(details.getPhoneNumber())
            .build();
        
        // 5. Send to Felix Pago
        FelixPagoTransactionResponse felixResponse = felixPagoClient.createTransaction(felixRequest);
        
        // 6. Create local remittance record
        Remittance remittance = Remittance.builder()
            .userId(UUID.fromString(command.getUserId()))
            .beneficiaryId(UUID.fromString(command.getBeneficiaryId()))
            .felixTransactionId(felixResponse.getId())
            .sourceAmount(command.getSourceAmount())
            .sourceCurrency(command.getSourceCurrency())
            .destinationAmount(felixResponse.getAmount())
            .destinationCurrency(felixResponse.getCurrency())
            .exchangeRate(calculateExchangeRate(command.getSourceAmount(), felixResponse.getAmount()))
            .fee(BigDecimal.ZERO) // Felix handles fees internally
            .status(mapFelixStatusToRemittanceStatus(felixResponse.getStatus()))
            .build();
        
        remittance = remittanceRepository.save(remittance);
        
        log.info("Remittance created successfully: {} with Felix ID: {}", 
            remittance.getId(), felixResponse.getId());
        
        return remittance.getId().toString();
    }
    
    private String generateExternalTransactionId(String userId) {
        return "fintech-" + userId.substring(0, 8) + "-" + UUID.randomUUID().toString().substring(0, 8);
    }
    
    private BeneficiaryDetails parseBeneficiaryDetails(String accountDetails) {
        try {
            return objectMapper.readValue(accountDetails, BeneficiaryDetails.class);
        } catch (Exception e) {
            log.error("Failed to parse beneficiary details: {}", accountDetails, e);
            throw new IllegalArgumentException("Invalid beneficiary account details format");
        }
    }
    
    private String mapPayoutMethodToAccountType(PayoutMethod payoutMethod) {
        return switch (payoutMethod) {
            case BANK_ACCOUNT -> "clabe";
            case MOBILE_WALLET -> "digital_wallet";
            case CASH_PICKUP -> "bank_account";
        };
    }
    
    private BigDecimal calculateExchangeRate(BigDecimal sourceAmount, BigDecimal destinationAmount) {
        if (sourceAmount.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ONE;
        }
        return destinationAmount.divide(sourceAmount, 6, BigDecimal.ROUND_HALF_UP);
    }
    
    private RemittanceStatus mapFelixStatusToRemittanceStatus(String felixStatus) {
        return switch (felixStatus) {
            case "CREATED" -> RemittanceStatus.CREATED;
            case "STARTED" -> RemittanceStatus.STARTED;
            case "CONFIRMED", "IN_PROGRESS" -> RemittanceStatus.IN_PROGRESS;
            case "COMPLETED" -> RemittanceStatus.COMPLETED;
            case "FAILED" -> RemittanceStatus.FAILED;
            case "CANCELLED" -> RemittanceStatus.CANCELLED;
            default -> RemittanceStatus.CREATED;
        };
    }
    
    @lombok.Data
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class BeneficiaryDetails {
        private String accountNumber;
        private String bankCode;
        private String accountType;
        private String city;
        private String state;
        private String phoneNumber;
        private String beneficiaryIdentifier;
        private String beneficiaryIdentifierType;
    }
}