package com.starenterprisesolutions.fintechplatform.wallet.integration.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TatumERC20TransferRequest {
    private String currency;
    private String to;
    private BigDecimal amount;
    private String fromPrivateKey;
}