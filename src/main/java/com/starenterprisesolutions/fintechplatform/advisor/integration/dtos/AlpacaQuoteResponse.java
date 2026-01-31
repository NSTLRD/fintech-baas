package com.starenterprisesolutions.fintechplatform.advisor.integration.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class AlpacaQuoteResponse {
    
    private String symbol;
    
    @JsonProperty("t")
    private LocalDateTime timestamp;
    
    @JsonProperty("bp")
    private BigDecimal bidPrice;
    
    @JsonProperty("ap")
    private BigDecimal askPrice;
    
    @JsonProperty("bs")
    private Long bidSize;
    
    @JsonProperty("as")
    private Long askSize;
    
    @JsonProperty("c")
    private String[] conditions;
    
    public BigDecimal getMidPrice() {
        if (bidPrice != null && askPrice != null) {
            return bidPrice.add(askPrice).divide(BigDecimal.valueOf(2), 4, java.math.RoundingMode.HALF_UP);
        }
        return null;
    }
    
    public BigDecimal getSpread() {
        if (bidPrice != null && askPrice != null) {
            return askPrice.subtract(bidPrice);
        }
        return null;
    }
}