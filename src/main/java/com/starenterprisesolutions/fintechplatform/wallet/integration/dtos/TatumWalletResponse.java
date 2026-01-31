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
public class TatumWalletResponse {
    private String id;
    private String currency;
    private BigDecimal balance;
    private boolean active;
    private String address;
}