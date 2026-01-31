package com.starenterprisesolutions.fintechplatform.wallet.dtos;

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
public class WalletResponseDto {

    private String id;
    private String userId;
    private String currency;
    private BigDecimal balance;
    private String address;
    private Boolean active;
    private LocalDateTime createdAt;
}