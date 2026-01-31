package com.starenterprisesolutions.fintechplatform.advisor.dtos;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class ExplainOrderResponseDto {
    
    private String explanation;
    private List<String> risks;
    private List<String> benefits;
    private List<String> confirmChecklist;
    private CostAnalysisDto costAnalysis;
    private String recommendation;
    private String disclaimer;
    
    @Data
    @Builder
    public static class CostAnalysisDto {
        private BigDecimal estimatedFees;
        private BigDecimal totalCost; // For buy orders
        private BigDecimal totalReceive; // For sell orders
        private BigDecimal impactOnPortfolio; // Percentage change
        private BigDecimal marginRequirement; // If applicable
    }
}