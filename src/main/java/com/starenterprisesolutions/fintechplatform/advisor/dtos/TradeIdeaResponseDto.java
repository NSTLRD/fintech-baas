package com.starenterprisesolutions.fintechplatform.advisor.dtos;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class TradeIdeaResponseDto {
    
    private String symbol;
    private LocalDateTime generatedAt;
    private TradeIdeaDto idea;
    private List<String> riskNotes;
    private String disclaimer;
    private BigDecimal confidence;
    
    @Data
    @Builder
    public static class TradeIdeaDto {
        private String bias; // BULLISH, BEARISH, NEUTRAL
        private EntryDto entry;
        private StopLossDto stop;
        private List<TakeProfitDto> takeProfit;
        private PositionSizingDto positionSizing;
        private String timeHorizon;
        private List<String> keyLevels;
        
        @Data
        @Builder
        public static class EntryDto {
            private String type; // ZONE, EXACT, MARKET
            private BigDecimal from;
            private BigDecimal to;
            private String reasoning;
        }
        
        @Data
        @Builder
        public static class StopLossDto {
            private String type; // EDUCATIONAL, TECHNICAL, PERCENTAGE
            private BigDecimal level;
            private String why;
            private BigDecimal riskAmount;
        }
        
        @Data
        @Builder
        public static class TakeProfitDto {
            private BigDecimal level;
            private BigDecimal percentage; // What % of position to close
            private String reasoning;
        }
        
        @Data
        @Builder
        public static class PositionSizingDto {
            private BigDecimal suggestedQty;
            private BigDecimal maxRiskAmount;
            private String note;
            private BigDecimal riskRewardRatio;
        }
    }
}