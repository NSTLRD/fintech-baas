package com.starenterprisesolutions.fintechplatform.advisor.commands;

import lombok.Builder;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
@Builder
public class GeneratePortfolioInsightCommand {
    
    private UUID userId;
    private String brokerAccountId;
    private Constraints constraints;
    private String correlationId;
    
    @Data
    @Builder
    public static class Constraints {
        private Double maxSingleAssetPct;
        private List<String> avoidSectors;
        private List<String> preferredAssets;
        private Double minCashPosition;
        private String rebalanceFrequency;
    }
}