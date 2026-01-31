package com.starenterprisesolutions.fintechplatform.investment.integration.dtos;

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
public class AlpacaOrderResponse {
    private String id;
    private String symbol;
    private String side;
    private String type;
    private String status;
    private BigDecimal qty;
    private BigDecimal filledQty;
    private BigDecimal filledPrice;
    private LocalDateTime submittedAt;
    private LocalDateTime filledAt;
}