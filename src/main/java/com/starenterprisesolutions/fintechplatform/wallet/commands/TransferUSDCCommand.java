package com.starenterprisesolutions.fintechplatform.wallet.commands;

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
public class TransferUSDCCommand {

    @NotBlank(message = "User ID is required")
    private String userId;
    
    @NotBlank(message = "Wallet ID is required")
    private String walletId;
    
    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be positive")
    private BigDecimal amount;
    
    @NotBlank(message = "Destination address is required")
    private String toAddress;
    
    private String memo;
}