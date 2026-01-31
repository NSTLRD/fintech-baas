package com.starenterprisesolutions.fintechplatform.remittance.integration.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FelixPagoSendRequest {
    private BigDecimal amount;
    private String currency;
    private String beneficiaryName;
    private String beneficiaryMiddleName;
    private String beneficiaryLastname;
    private String beneficiarySecondLastname;
    private String country;
    private String city;
    private String state;
    private String externalTransactionId;
    private String accountIdentifierType; // "clabe", "bank_account", etc.
    private String bankCode;
    private String accountIdentifierNumber;
    private String accountType; // "C" or "S"
    private String beneficiaryIdentifier;
    private String beneficiaryIdentifierType;
    private String beneficiaryPhoneNumber;
}