package com.starenterprisesolutions.fintechplatform.wallet.commands;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateWalletCommand {

    @NotBlank(message = "User ID is required")
    private String userId;

    @Builder.Default
    private String currency = "USDC";
}