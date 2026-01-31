package com.starenterprisesolutions.fintechplatform.advisor.services;

import com.starenterprisesolutions.fintechplatform.advisor.integration.AlpacaMarketDataClient;
import com.starenterprisesolutions.fintechplatform.advisor.integration.dtos.AlpacaBarResponse;
import com.starenterprisesolutions.fintechplatform.advisor.integration.dtos.AlpacaQuoteResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class MarketDataService {
    
    private final AlpacaMarketDataClient alpacaMarketDataClient;
    private final TechnicalIndicatorService technicalIndicatorService;
    private final MLPredictionService mlPredictionService;
    
    @Cacheable(value = "marketData", key = "#symbol + #timeframe + #lookbackDays")
    public EnhancedMarketDataDto getMarketData(String symbol, String timeframe, Integer lookbackDays) {
        log.info("Fetching enhanced market data for symbol: {} timeframe: {} lookback: {}", symbol, timeframe, lookbackDays);
        
        try {
            LocalDate endDate = LocalDate.now();
            LocalDate startDate = endDate.minusDays(lookbackDays);
            
            // Get historical bars from Alpaca
            AlpacaBarResponse barResponse = alpacaMarketDataClient.getBars(symbol, timeframe, startDate, endDate);
            List<AlpacaBarResponse.Bar> bars = barResponse != null ? barResponse.getBars() : Collections.emptyList();
            
            // Get latest quote
            AlpacaQuoteResponse quote = alpacaMarketDataClient.getLatestQuote(symbol);
            
            // Calculate technical indicators
            TechnicalIndicatorService.TechnicalAnalysisResult technicalAnalysis = null;
            if (!bars.isEmpty()) {
                technicalAnalysis = technicalIndicatorService.performComprehensiveAnalysis(bars);
            }
            
            // Perform ML analysis
            MLPredictionService.MLAnalysisResult mlAnalysis = null;
            if (!bars.isEmpty()) {
                mlAnalysis = mlPredictionService.performComprehensiveAnalysis(bars);
            }
            
            // Check if market is open
            boolean marketOpen = alpacaMarketDataClient.isMarketOpen();
            
            return EnhancedMarketDataDto.builder()
                .symbol(symbol)
                .timeframe(timeframe)
                .lookbackDays(lookbackDays)
                .bars(bars)
                .currentQuote(quote)
                .technicalAnalysis(technicalAnalysis)
                .mlAnalysis(mlAnalysis)
                .marketOpen(marketOpen)
                .dataQuality(calculateDataQuality(bars))
                .build();
                
        } catch (Exception e) {
            log.error("Error fetching market data for symbol: {}", symbol, e);
            
            // Return minimal data on error
            return EnhancedMarketDataDto.builder()
                .symbol(symbol)
                .timeframe(timeframe)
                .lookbackDays(lookbackDays)
                .bars(Collections.emptyList())
                .marketOpen(false)
                .dataQuality("LOW")
                .error("Failed to fetch market data: " + e.getMessage())
                .build();
        }
    }
    
    @Cacheable(value = "quickQuote", key = "#symbol")
    public AlpacaQuoteResponse getQuickQuote(String symbol) {
        log.debug("Fetching quick quote for symbol: {}", symbol);
        return alpacaMarketDataClient.getLatestQuote(symbol);
    }
    
    @Cacheable(value = "marketStatus")
    public boolean isMarketOpen() {
        return alpacaMarketDataClient.isMarketOpen();
    }
    
    public MarketSummaryDto getMarketSummary(String symbol, Integer lookbackDays) {
        EnhancedMarketDataDto marketData = getMarketData(symbol, "1Day", lookbackDays);
        
        if (marketData.getBars().isEmpty()) {
            return MarketSummaryDto.builder()
                .symbol(symbol)
                .status("No data available")
                .build();
        }
        
        List<AlpacaBarResponse.Bar> bars = marketData.getBars();
        AlpacaBarResponse.Bar latestBar = bars.get(bars.size() - 1);
        AlpacaBarResponse.Bar previousBar = bars.size() > 1 ? bars.get(bars.size() - 2) : latestBar;
        
        java.math.BigDecimal change = latestBar.getClose().subtract(previousBar.getClose());
        java.math.BigDecimal changePercent = change.divide(previousBar.getClose(), 4, java.math.RoundingMode.HALF_UP)
            .multiply(java.math.BigDecimal.valueOf(100));
        
        return MarketSummaryDto.builder()
            .symbol(symbol)
            .currentPrice(latestBar.getClose())
            .change(change)
            .changePercent(changePercent)
            .volume(latestBar.getVolume())
            .high52Week(findHighest(bars))
            .low52Week(findLowest(bars))
            .avgVolume(calculateAverageVolume(bars))
            .marketCap(null) // Would need additional data
            .status("ACTIVE")
            .build();
    }
    
    private String calculateDataQuality(List<AlpacaBarResponse.Bar> bars) {
        if (bars.isEmpty()) return "NO_DATA";
        if (bars.size() < 10) return "LOW";
        if (bars.size() < 50) return "MEDIUM";
        return "HIGH";
    }
    
    private java.math.BigDecimal findHighest(List<AlpacaBarResponse.Bar> bars) {
        return bars.stream()
            .map(AlpacaBarResponse.Bar::getHigh)
            .max(java.math.BigDecimal::compareTo)
            .orElse(java.math.BigDecimal.ZERO);
    }
    
    private java.math.BigDecimal findLowest(List<AlpacaBarResponse.Bar> bars) {
        return bars.stream()
            .map(AlpacaBarResponse.Bar::getLow)
            .min(java.math.BigDecimal::compareTo)
            .orElse(java.math.BigDecimal.ZERO);
    }
    
    private Long calculateAverageVolume(List<AlpacaBarResponse.Bar> bars) {
        return (long) bars.stream()
            .mapToLong(AlpacaBarResponse.Bar::getVolume)
            .average()
            .orElse(0.0);
    }
    
    @lombok.Data
    @lombok.Builder
    public static class EnhancedMarketDataDto {
        private String symbol;
        private String timeframe;
        private Integer lookbackDays;
        private List<AlpacaBarResponse.Bar> bars;
        private AlpacaQuoteResponse currentQuote;
        private TechnicalIndicatorService.TechnicalAnalysisResult technicalAnalysis;
        private MLPredictionService.MLAnalysisResult mlAnalysis;
        private Boolean marketOpen;
        private String dataQuality;
        private String error;
    }
    
    @lombok.Data
    @lombok.Builder
    public static class MarketSummaryDto {
        private String symbol;
        private java.math.BigDecimal currentPrice;
        private java.math.BigDecimal change;
        private java.math.BigDecimal changePercent;
        private Long volume;
        private java.math.BigDecimal high52Week;
        private java.math.BigDecimal low52Week;
        private Long avgVolume;
        private java.math.BigDecimal marketCap;
        private String status;
    }
}