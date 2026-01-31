package com.starenterprisesolutions.fintechplatform.advisor.dtos;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Data
public class CreateAlertRequestDto {
    
    @NotNull(message = "User ID is required")
    private UUID userId;
    
    @NotBlank(message = "Symbol is required")
    private String symbol;
    
    @NotNull(message = "Rule type is required")
    private RuleType ruleType;
    
    @DecimalMin(value = "0.0", message = "Threshold value must be positive")
    private BigDecimal thresholdValue;
    
    private String timeframe = "1D";
    
    @NotNull(message = "Condition is required")
    private ConditionType condition;
    
    private List<DeliveryMethod> delivery = List.of(DeliveryMethod.PUSH);
    
    private String description;
    
    public enum RuleType {
        RSI_BELOW, RSI_ABOVE, 
        PRICE_BELOW, PRICE_ABOVE,
        SMA_CROSS_UP, SMA_CROSS_DOWN,
        VOLUME_SPIKE,
        MACD_BULLISH, MACD_BEARISH
    }
    
    public enum ConditionType {
        ABOVE, BELOW, EQUALS, CROSSES_UP, CROSSES_DOWN
    }
    
    public enum DeliveryMethod {
        PUSH, EMAIL, SMS, IN_APP
    }
}