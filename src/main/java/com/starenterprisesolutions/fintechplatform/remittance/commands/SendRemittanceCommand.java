package com.starenterprisesolutions.fintechplatform.remittance.commands;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SendRemittanceCommand {

    @NotBlank(message = "User ID is required")
    private String userId;
    
    @NotBlank(message = "Beneficiary ID is required")
    private String beneficiaryId;
    
    @NotNull(message = "Source amount is required")
    @Positive(message = "Amount must be positive")
    private BigDecimal sourceAmount;
    
    @NotBlank(message = "Source currency is required")
    private String sourceCurrency = "USD";
}