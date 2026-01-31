package com.starenterprisesolutions.fintechplatform.investment.dtos;

import com.starenterprisesolutions.fintechplatform.investment.domain.OrderSide;
import com.starenterprisesolutions.fintechplatform.investment.domain.OrderStatus;
import com.starenterprisesolutions.fintechplatform.investment.domain.OrderType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponseDto {
    
    private String id;
    private String symbol;
    private OrderSide side;
    private OrderType type;
    private BigDecimal quantity;
    private BigDecimal limitPrice;
    private BigDecimal filledPrice;
    private BigDecimal filledQuantity;
    private OrderStatus status;
    private LocalDateTime submittedAt;
    private LocalDateTime filledAt;
}