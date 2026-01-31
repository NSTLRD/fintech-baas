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
public class AlpacaPositionResponse {
    private String assetId;
    private String symbol;
    private String exchange;
    private String assetClass;
    private String avgEntryPrice;
    private BigDecimal qty;
    private String side;
    private BigDecimal marketValue;
    private BigDecimal costBasis;
    private BigDecimal unrealizedPl;
    private BigDecimal unrealizedPlpc;
    private BigDecimal unrealizedIntraday;
    private BigDecimal unrealizedIntradayPlpc;
    private BigDecimal currentPrice;
    private BigDecimal lastdayPrice;
    private BigDecimal changeToday;
}