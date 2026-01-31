package com.starenterprisesolutions.fintechplatform.advisor.dtos;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class TradeIdeaRequestDto {
    
    @NotBlank(message = "Symbol is required")
    private String symbol;
    
    @NotNull(message = "Trading style is required")
    private TradingStyle style;
    
    @NotNull(message = "Risk profile is required")
    private RiskProfile riskProfile;
    
    @DecimalMin(value = "1.0", message = "Capital must be at least $1")
    private BigDecimal capital;
    
    @NotBlank(message = "Timeframe is required")
    private String timeframe; // 1H, 4H, 1D
    
    @Min(value = 1, message = "Lookback days must be at least 1")
    private Integer lookbackDays = 30;
    
    public enum TradingStyle {
        SWING, DAY_TRADE, POSITION, SCALP
    }
    
    public enum RiskProfile {
        LOW, MEDIUM, HIGH
    }
}