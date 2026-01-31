package com.starenterprisesolutions.fintechplatform.advisor.commands;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class GenerateMarketInsightCommand {
    
    private UUID userId;
    private String symbol;
    private String timeframe;
    private Integer lookbackDays;
    private UserContext userContext;
    private String correlationId;
    
    @Data
    @Builder
    public static class UserContext {
        private String riskProfile;
        private String horizon;
        private String goal;
    }
}