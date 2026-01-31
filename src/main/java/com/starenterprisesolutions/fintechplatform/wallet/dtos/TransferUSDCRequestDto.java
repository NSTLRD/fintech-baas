package com.starenterprisesolutions.fintechplatform.wallet.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransferUSDCRequestDto {
    private String fromWalletId;
    private String toAddress;
    private BigDecimal amount;
}