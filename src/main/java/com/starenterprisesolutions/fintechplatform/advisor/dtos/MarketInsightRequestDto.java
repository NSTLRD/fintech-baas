package com.starenterprisesolutions.fintechplatform.advisor.dtos;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MarketInsightRequestDto {
    
    @NotBlank(message = "Symbol is required")
    private String symbol;
    
    @NotBlank(message = "Timeframe is required")
    private String timeframe; // 1D, 1H, 15M
    
    @Min(value = 1, message = "Lookback days must be at least 1")
    private Integer lookbackDays = 90;
    
    @Valid
    private UserContextDto userContext;
    
    @Data
    public static class UserContextDto {
        @NotNull(message = "Risk profile is required")
        private RiskProfile riskProfile;
        
        @NotNull(message = "Investment horizon is required")
        private InvestmentHorizon horizon;
        
        private String goal;
        
        public enum RiskProfile {
            LOW, MEDIUM, HIGH
        }
        
        public enum InvestmentHorizon {
            SHORT_TERM, MEDIUM_TERM, LONG_TERM
        }
    }
}