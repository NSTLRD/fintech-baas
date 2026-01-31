package com.starenterprisesolutions.fintechplatform.shared.correlation;

import lombok.Data;

import java.util.UUID;

@Data
public class CorrelationIdHolder {
    
    private static final ThreadLocal<String> CORRELATION_ID = new ThreadLocal<>();
    
    public static void set(String correlationId) {
        CORRELATION_ID.set(correlationId);
    }
    
    public static String get() {
        return CORRELATION_ID.get();
    }
    
    public static String getOrGenerate() {
        String correlationId = CORRELATION_ID.get();
        if (correlationId == null) {
            correlationId = UUID.randomUUID().toString();
            CORRELATION_ID.set(correlationId);
        }
        return correlationId;
    }
    
    public static void clear() {
        CORRELATION_ID.remove();
    }

    public static String getCurrentCorrelationId() {
        return CORRELATION_ID.get();
    }
}