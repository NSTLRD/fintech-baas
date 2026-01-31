package com.starenterprisesolutions.fintechplatform.remittance.integration.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FelixPagoWebhookPayload {
    private String providerId;
    private String callbackUrl;
    private List<FelixPagoNotification> notifications;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FelixPagoNotification {
        private FelixPagoTransactionResponse transaction;
        private List<FelixPagoNotificationDelta> deltas;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FelixPagoNotificationDelta {
        private String oldStatus;
        private String newStatus;
        private String updatedAt;
        private List<FelixPagoChangedField> changedFields;
    }
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FelixPagoChangedField {
        private String field;
        private String previousValue;
        private String newValue;
    }
}