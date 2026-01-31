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
public class AlpacaOrdersResponse {
    private String id;
    private String clientOrderId;
    private LocalDateTime createdAt;
    private String symbol;
    private String assetClass;
    private BigDecimal qty;
    private BigDecimal filledQty;
    private String orderType;
    private String side;
    private String timeInForce;
    private BigDecimal limitPrice;
    private BigDecimal stopPrice;
    private String status;
    private BigDecimal filledAvgPrice;
    private LocalDateTime submittedAt;
    private LocalDateTime filledAt;
    private LocalDateTime canceledAt;
    private LocalDateTime expiredAt;
    private LocalDateTime replacedAt;
}