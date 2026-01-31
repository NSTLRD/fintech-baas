package com.starenterprisesolutions.fintechplatform.advisor.dtos;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class PortfolioInsightResponseDto {
    
    private LocalDateTime generatedAt;
    private PortfolioOverviewDto overview;
    private List<SuggestionDto> suggestions;
    private String disclaimer;
    
    @Data
    @Builder
    public static class PortfolioOverviewDto {
        private String riskLevel;
        private BigDecimal diversificationScore;
        private BigDecimal totalValue;
        private Integer positionCount;
        private BigDecimal cashPercentage;
        private List<ConcentrationDto> topConcentrations;
        
        @Data
        @Builder
        public static class ConcentrationDto {
            private String symbol;
            private BigDecimal percentage;
            private String sector;
        }
    }
    
    @Data
    @Builder
    public static class SuggestionDto {
        private String type; // DIVERSIFICATION, REBALANCE, REDUCE_CONCENTRATION
        private String title;
        private String detail;
        private List<String> candidates;
        private String priority; // LOW, MEDIUM, HIGH
        private String actionable; // Specific action user can take
    }
}