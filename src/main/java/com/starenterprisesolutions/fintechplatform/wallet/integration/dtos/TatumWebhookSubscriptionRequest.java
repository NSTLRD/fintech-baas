package com.starenterprisesolutions.fintechplatform.wallet.integration.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TatumWebhookSubscriptionRequest {
    private String type;
    private TatumWebhookAttributes attr;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TatumWebhookAttributes {
        private String address;
        private String chain;
        private String url;
    }
}