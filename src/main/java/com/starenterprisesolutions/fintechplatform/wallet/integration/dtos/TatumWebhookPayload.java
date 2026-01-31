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
public class TatumWebhookPayload {
    private String subscriptionType;
    private TatumWebhookData data;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TatumWebhookData {
        private String chain;
        private String hash;
        private String blockNumber;
        private String from;
        private String to;
        private String value;
        private String symbol;
        private String tokenAddress;
        private Integer decimals;
        private String transactionType;
        private String status;
        private String timestamp;
    }
}