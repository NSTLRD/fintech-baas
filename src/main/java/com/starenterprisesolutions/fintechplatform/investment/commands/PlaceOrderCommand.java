package com.starenterprisesolutions.fintechplatform.investment.commands;

import com.starenterprisesolutions.fintechplatform.investment.domain.OrderSide;
import com.starenterprisesolutions.fintechplatform.investment.domain.OrderType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlaceOrderCommand {

    @NotNull(message = "User ID is required")
    private UUID userId;

    @NotBlank(message = "Symbol is required")
    private String symbol;
    
    @NotBlank(message = "Order side is required")
    private String side;
    
    @NotBlank(message = "Order type is required")
    private String orderType;
    
    private String timeInForce;
    
    @NotNull(message = "Quantity is required")
    @Positive(message = "Quantity must be positive")
    private BigDecimal quantity;
    
    private BigDecimal limitPrice; // for limit orders
}