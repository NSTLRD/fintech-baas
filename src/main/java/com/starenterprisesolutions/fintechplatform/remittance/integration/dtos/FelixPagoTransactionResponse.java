package com.starenterprisesolutions.fintechplatform.remittance.integration.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FelixPagoTransactionResponse {
    private String id;
    private String externalTransactionId;
    private BigDecimal amount;
    private String currency;
    private String status; // CREATED, STARTED, CONFIRMED, IN_PROGRESS, COMPLETED, FAILED, CANCELLED, REFUNDED
    private String providerId;
    private String senderId;
    private String beneficiaryName;
    private String beneficiaryMiddleName;
    private String beneficiaryLastname;
    private String beneficiarySecondLastname;
    private String accountIdentifierType;
    private String bankCode;
    private String accountIdentifierNumber;
    private String accountType;
    private String beneficiaryIdentifier;
    private String beneficiaryIdentifierType;
    private String country;
    private String city;
    private String state;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Object metafields;
    private String url;
    private String beneficiaryPhoneNumber;
}