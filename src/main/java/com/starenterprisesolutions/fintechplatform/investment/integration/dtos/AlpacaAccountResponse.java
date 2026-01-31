package com.starenterprisesolutions.fintechplatform.investment.integration.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlpacaAccountResponse {
    private String id;
    private String accountNumber;
    private String status;
    private String cryptoStatus;
    private String currency;
    private BigDecimal lastEquity;
    private LocalDateTime createdAt;
    private String accountType;
    private List<String> enabledAssets;
    private BigDecimal equity;
    private BigDecimal cash;
    private BigDecimal buyingPower;
}