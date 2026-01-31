package com.starenterprisesolutions.fintechplatform.investment.integration.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlpacaOrderRequest {
    private String symbol;
    private String side; // buy or sell
    private String type; // market or limit
    private String timeInForce; // day, gtc, etc
    private BigDecimal qty;
    private BigDecimal limitPrice; // for limit orders
}