package com.starenterprisesolutions.fintechplatform.advisor.dtos;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class MarketInsightResponseDto {
    
    private String symbol;
    private LocalDateTime generatedAt;
    private TechnicalIndicatorsDto indicators;
    private RiskAssessmentDto risk;
    private InsightDto insight;
    private Double confidence;
    
    @Data
    @Builder
    public static class TechnicalIndicatorsDto {
        private BigDecimal rsi14;
        private BigDecimal sma20;
        private BigDecimal sma50;
        private BigDecimal sma200;
        private MacdDto macd;
        private BigDecimal volumeRatio;
        private BigDecimal volatility;
        
        @Data
        @Builder
        public static class MacdDto {
            private BigDecimal value;
            private BigDecimal signal;
            private BigDecimal histogram;
        }
    }
    
    @Data
    @Builder
    public static class RiskAssessmentDto {
        private String level; // LOW, MEDIUM, HIGH
        private List<String> reasons;
        private BigDecimal score; // 0.0 to 1.0
    }
    
    @Data
    @Builder
    public static class InsightDto {
        private String summary;
        private List<ScenarioDto> scenarios;
        private String disclaimer;
        private List<String> keyPoints;
        
        @Data
        @Builder
        public static class ScenarioDto {
            private String title;
            private String text;
            private String probability; // LOW, MEDIUM, HIGH
        }
    }
}