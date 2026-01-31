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
public class TatumTransactionHistoryResponse {
    private List<TatumTransaction> data;
    private TatumPagination pagination;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TatumTransaction {
        private String hash;
        private String blockNumber;
        private String timestamp;
        private String from;
        private String to;
        private String value;
        private String symbol;
        private String tokenAddress;
        private Integer decimals;
        private String transactionType;
        private String status;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TatumPagination {
        private Integer limit;
        private Integer offset;
        private Boolean hasNext;
    }
}