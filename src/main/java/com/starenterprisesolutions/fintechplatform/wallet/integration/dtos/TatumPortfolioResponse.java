package com.starenterprisesolutions.fintechplatform.wallet.integration.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TatumPortfolioResponse {
    private List<TatumAsset> assets;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TatumAsset {
        private String address;
        private String tokenAddress;
        private String symbol;
        private String name;
        private Integer decimals;
        private String type;
        private BigDecimal balance;
        private String balanceRaw;
        private BigDecimal price;
        private BigDecimal totalValueUsd;
    }
}