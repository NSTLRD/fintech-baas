package com.starenterprisesolutions.fintechplatform.advisor.dtos;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class ExplainOrderRequestDto {
    
    @NotBlank(message = "Symbol is required")
    private String symbol;
    
    @NotNull(message = "Order side is required")
    private OrderSide side;
    
    @NotNull(message = "Order type is required")
    private OrderType type;
    
    @DecimalMin(value = "0.0", message = "Limit price must be positive")
    private BigDecimal limitPrice; // Required for LIMIT orders
    
    @DecimalMin(value = "0.0", message = "Stop price must be positive")
    private BigDecimal stopPrice; // Required for STOP orders
    
    @DecimalMin(value = "0.01", message = "Quantity must be at least 0.01")
    private BigDecimal qty;
    
    private String timeInForce = "DAY";
    
    public enum OrderSide {
        BUY, SELL
    }
    
    public enum OrderType {
        MARKET, LIMIT, STOP, STOP_LIMIT
    }
}