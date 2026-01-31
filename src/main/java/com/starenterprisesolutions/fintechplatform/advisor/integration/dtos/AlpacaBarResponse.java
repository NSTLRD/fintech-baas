package com.starenterprisesolutions.fintechplatform.advisor.integration.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class AlpacaBarResponse {
    
    private String symbol;
    private List<Bar> bars;
    
    @Data
    public static class Bar {
        @JsonProperty("t")
        private LocalDateTime timestamp;
        
        @JsonProperty("o")
        private BigDecimal open;
        
        @JsonProperty("h")
        private BigDecimal high;
        
        @JsonProperty("l")
        private BigDecimal low;
        
        @JsonProperty("c")
        private BigDecimal close;
        
        @JsonProperty("v")
        private Long volume;
        
        @JsonProperty("n")
        private Integer tradeCount;
        
        @JsonProperty("vw")
        private BigDecimal volumeWeightedAveragePrice;
    }
}