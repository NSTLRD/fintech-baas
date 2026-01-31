package com.starenterprisesolutions.fintechplatform.investment.dtos;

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

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlaceOrderRequestDto {
    
    @NotBlank(message = "Symbol is required")
    private String symbol;
    
    @NotNull(message = "Order side is required")
    private OrderSide side;
    
    @NotNull(message = "Order type is required")
    private OrderType type;
    
    @NotNull(message = "Quantity is required")
    @Positive(message = "Quantity must be positive")
    private BigDecimal quantity;
    
    private BigDecimal limitPrice;

    private String timeInForce;

    public @NotBlank(message = "Order type is required") String getOrderType() {
    return this.type.name();
    }
}