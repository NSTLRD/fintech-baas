package com.starenterprisesolutions.fintechplatform.advisor.services;

import com.starenterprisesolutions.fintechplatform.advisor.integration.dtos.AlpacaBarResponse;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.math3.linear.MatrixUtils;
import org.apache.commons.math3.linear.RealMatrix;
import org.apache.commons.math3.stat.correlation.PearsonsCorrelation;
import org.apache.commons.math3.stat.regression.SimpleRegression;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
@Slf4j
public class MLPredictionService {
    
    private final TechnicalIndicatorService technicalIndicatorService;
    
    /**
     * Linear regression model for price prediction
     */
    public PricePrediction predictPriceUsingLinearRegression(List<AlpacaBarResponse.Bar> bars, int periodsAhead) {
        if (bars.size() < 10) {
            return createDefaultPrediction("Insufficient data for linear regression");
        }
        
        try {
            SimpleRegression regression = new SimpleRegression();
            
            // Add data points (time index, close price)
            for (int i = 0; i < bars.size(); i++) {
                regression.addData(i, bars.get(i).getClose().doubleValue());
            }
            
            // Predict future prices
            double nextPrice = regression.predict(bars.size());
            double futurePrice = regression.predict(bars.size() + periodsAhead - 1);
            
            // Calculate confidence based on R-squared
            double rSquared = regression.getRSquare();
            double confidence = Math.max(0.1, Math.min(0.95, rSquared));
            
            return PricePrediction.builder()
                .predictedPrice(BigDecimal.valueOf(nextPrice).setScale(2, RoundingMode.HALF_UP))
                .futurePrediction(BigDecimal.valueOf(futurePrice).setScale(2, RoundingMode.HALF_UP))
                .confidence(BigDecimal.valueOf(confidence).setScale(2, RoundingMode.HALF_UP))
                .model("Linear Regression")
                .rSquared(BigDecimal.valueOf(rSquared).setScale(4, RoundingMode.HALF_UP))
                .periodsAhead(periodsAhead)
                .predictionTime(LocalDateTime.now())
                .dataPoints(bars.size())
                .build();
                
        } catch (Exception e) {
            log.error("Error in linear regression prediction", e);
            return createDefaultPrediction("Linear regression calculation failed");
        }
    }
    
    /**
     * Moving average convergence model
     */
    public TrendPrediction predictTrendUsingMovingAverages(List<AlpacaBarResponse.Bar> bars) {
        if (bars.size() < 50) {
            return TrendPrediction.builder()
                .trend("NEUTRAL")
                .strength(BigDecimal.valueOf(0.5))
                .confidence(BigDecimal.valueOf(0.3))
                .reason("Insufficient data for trend analysis")
                .build();
        }
        
        try {
            BigDecimal sma20 = technicalIndicatorService.calculateSMA(bars, 20);
            BigDecimal sma50 = technicalIndicatorService.calculateSMA(bars, 50);
            BigDecimal currentPrice = bars.get(bars.size() - 1).getClose();
            
            // Trend determination logic
            String trend = "NEUTRAL";
            BigDecimal strength = BigDecimal.valueOf(0.5);
            
            if (sma20 != null && sma50 != null) {
                if (currentPrice.compareTo(sma20) > 0 && sma20.compareTo(sma50) > 0) {
                    trend = "BULLISH";
                    strength = calculateTrendStrength(currentPrice, sma20, sma50);
                } else if (currentPrice.compareTo(sma20) < 0 && sma20.compareTo(sma50) < 0) {
                    trend = "BEARISH";
                    strength = calculateTrendStrength(sma50, sma20, currentPrice);
                }
            }
            
            return TrendPrediction.builder()
                .trend(trend)
                .strength(strength)
                .confidence(BigDecimal.valueOf(0.75))
                .reason("Based on SMA20 and SMA50 convergence analysis")
                .supportLevel(sma50)
                .resistanceLevel(findResistanceLevel(bars))
                .build();
                
        } catch (Exception e) {
            log.error("Error in trend prediction", e);
            return TrendPrediction.builder()
                .trend("NEUTRAL")
                .strength(BigDecimal.valueOf(0.5))
                .confidence(BigDecimal.valueOf(0.1))
                .reason("Trend calculation failed")
                .build();
        }
    }
    
    /**
     * Volatility prediction using historical volatility
     */
    public VolatilityPrediction predictVolatility(List<AlpacaBarResponse.Bar> bars, int period) {
        if (bars.size() < period + 1) {
            return VolatilityPrediction.builder()
                .volatility(BigDecimal.valueOf(0.15))
                .classification("MEDIUM")
                .confidence(BigDecimal.valueOf(0.3))
                .build();
        }
        
        try {
            List<BigDecimal> returns = calculateReturns(bars);
            BigDecimal volatility = calculateHistoricalVolatility(returns, period);
            
            String classification = classifyVolatility(volatility);
            BigDecimal confidence = BigDecimal.valueOf(0.7);
            
            return VolatilityPrediction.builder()
                .volatility(volatility)
                .classification(classification)
                .confidence(confidence)
                .period(period)
                .averageReturn(calculateAverageReturn(returns))
                .maxDrawdown(calculateMaxDrawdown(bars))
                .build();
                
        } catch (Exception e) {
            log.error("Error calculating volatility prediction", e);
            return VolatilityPrediction.builder()
                .volatility(BigDecimal.valueOf(0.15))
                .classification("MEDIUM")
                .confidence(BigDecimal.valueOf(0.1))
                .build();
        }
    }
    
    /**
     * Pattern recognition using basic technical patterns
     */
    public PatternRecognition recognizePatterns(List<AlpacaBarResponse.Bar> bars) {
        if (bars.size() < 20) {
            return PatternRecognition.builder()
                .patterns(List.of())
                .confidence(BigDecimal.valueOf(0.1))
                .build();
        }
        
        List<String> detectedPatterns = new ArrayList<>();
        
        try {
            // Simple pattern detection
            if (detectDoubleTop(bars)) {
                detectedPatterns.add("DOUBLE_TOP");
            }
            if (detectDoubleBottom(bars)) {
                detectedPatterns.add("DOUBLE_BOTTOM");
            }
            if (detectBreakout(bars)) {
                detectedPatterns.add("BREAKOUT");
            }
            if (detectHeadAndShoulders(bars)) {
                detectedPatterns.add("HEAD_AND_SHOULDERS");
            }
            
            BigDecimal confidence = detectedPatterns.isEmpty() ? 
                BigDecimal.valueOf(0.1) : BigDecimal.valueOf(0.6);
            
            return PatternRecognition.builder()
                .patterns(detectedPatterns)
                .confidence(confidence)
                .dataPoints(bars.size())
                .analysisTime(LocalDateTime.now())
                .build();
                
        } catch (Exception e) {
            log.error("Error in pattern recognition", e);
            return PatternRecognition.builder()
                .patterns(List.of())
                .confidence(BigDecimal.valueOf(0.1))
                .build();
        }
    }
    
    /**
     * Comprehensive ML analysis combining all models
     */
    public MLAnalysisResult performComprehensiveAnalysis(List<AlpacaBarResponse.Bar> bars) {
        return MLAnalysisResult.builder()
            .pricePrediction(predictPriceUsingLinearRegression(bars, 5))
            .trendPrediction(predictTrendUsingMovingAverages(bars))
            .volatilityPrediction(predictVolatility(bars, 20))
            .patternRecognition(recognizePatterns(bars))
            .overallScore(calculateOverallScore(bars))
            .recommendation(generateRecommendation(bars))
            .build();
    }
    
    // Helper methods
    private List<BigDecimal> calculateReturns(List<AlpacaBarResponse.Bar> bars) {
        List<BigDecimal> returns = new ArrayList<>();
        for (int i = 1; i < bars.size(); i++) {
            BigDecimal current = bars.get(i).getClose();
            BigDecimal previous = bars.get(i - 1).getClose();
            BigDecimal returnValue = current.subtract(previous).divide(previous, 6, RoundingMode.HALF_UP);
            returns.add(returnValue);
        }
        return returns;
    }
    
    private BigDecimal calculateHistoricalVolatility(List<BigDecimal> returns, int period) {
        if (returns.size() < period) return BigDecimal.valueOf(0.15);
        
        List<BigDecimal> recentReturns = returns.subList(returns.size() - period, returns.size());
        BigDecimal mean = recentReturns.stream()
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .divide(BigDecimal.valueOf(period), 6, RoundingMode.HALF_UP);
        
        BigDecimal variance = recentReturns.stream()
            .map(ret -> ret.subtract(mean).pow(2))
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .divide(BigDecimal.valueOf(period - 1), 6, RoundingMode.HALF_UP);
        
        return BigDecimal.valueOf(Math.sqrt(variance.doubleValue()) * Math.sqrt(252)); // Annualized
    }
    
    private String classifyVolatility(BigDecimal volatility) {
        double vol = volatility.doubleValue();
        if (vol < 0.15) return "LOW";
        if (vol < 0.30) return "MEDIUM";
        return "HIGH";
    }
    
    private BigDecimal calculateTrendStrength(BigDecimal price1, BigDecimal price2, BigDecimal price3) {
        BigDecimal diff1 = price1.subtract(price2).abs();
        BigDecimal diff2 = price2.subtract(price3).abs();
        BigDecimal totalDiff = diff1.add(diff2);
        
        if (totalDiff.compareTo(BigDecimal.ZERO) == 0) return BigDecimal.valueOf(0.5);
        
        return diff1.add(diff2).divide(price1.add(price2).add(price3), 4, RoundingMode.HALF_UP)
            .multiply(BigDecimal.valueOf(10)).min(BigDecimal.ONE);
    }
    
    private BigDecimal findResistanceLevel(List<AlpacaBarResponse.Bar> bars) {
        return bars.stream()
            .map(AlpacaBarResponse.Bar::getHigh)
            .max(BigDecimal::compareTo)
            .orElse(BigDecimal.ZERO);
    }
    
    private BigDecimal calculateAverageReturn(List<BigDecimal> returns) {
        if (returns.isEmpty()) return BigDecimal.ZERO;
        return returns.stream()
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .divide(BigDecimal.valueOf(returns.size()), 6, RoundingMode.HALF_UP);
    }
    
    private BigDecimal calculateMaxDrawdown(List<AlpacaBarResponse.Bar> bars) {
        BigDecimal maxPrice = BigDecimal.ZERO;
        BigDecimal maxDrawdown = BigDecimal.ZERO;
        
        for (AlpacaBarResponse.Bar bar : bars) {
            BigDecimal price = bar.getClose();
            maxPrice = maxPrice.max(price);
            BigDecimal drawdown = maxPrice.subtract(price).divide(maxPrice, 4, RoundingMode.HALF_UP);
            maxDrawdown = maxDrawdown.max(drawdown);
        }
        
        return maxDrawdown;
    }
    
    // Simple pattern detection methods
    private boolean detectDoubleTop(List<AlpacaBarResponse.Bar> bars) {
        // Simplified double top detection
        if (bars.size() < 10) return false;
        List<BigDecimal> highs = bars.stream().map(AlpacaBarResponse.Bar::getHigh).toList();
        // Implementation would involve finding two similar peaks
        return false; // Placeholder
    }
    
    private boolean detectDoubleBottom(List<AlpacaBarResponse.Bar> bars) {
        // Simplified double bottom detection
        return false; // Placeholder
    }
    
    private boolean detectBreakout(List<AlpacaBarResponse.Bar> bars) {
        // Simplified breakout detection
        return false; // Placeholder
    }
    
    private boolean detectHeadAndShoulders(List<AlpacaBarResponse.Bar> bars) {
        // Simplified head and shoulders detection
        return false; // Placeholder
    }
    
    private BigDecimal calculateOverallScore(List<AlpacaBarResponse.Bar> bars) {
        // Composite score based on multiple factors
        return BigDecimal.valueOf(0.65); // Placeholder
    }
    
    private String generateRecommendation(List<AlpacaBarResponse.Bar> bars) {
        return "Hold position based on current analysis"; // Placeholder
    }
    
    private PricePrediction createDefaultPrediction(String reason) {
        BigDecimal currentPrice = BigDecimal.valueOf(100); // Placeholder
        return PricePrediction.builder()
            .predictedPrice(currentPrice)
            .futurePrediction(currentPrice)
            .confidence(BigDecimal.valueOf(0.1))
            .model("Default")
            .rSquared(BigDecimal.ZERO)
            .periodsAhead(1)
            .predictionTime(LocalDateTime.now())
            .dataPoints(0)
            .error(reason)
            .build();
    }
    
    // Result DTOs
    @Data
    @Builder
    public static class PricePrediction {
        private BigDecimal predictedPrice;
        private BigDecimal futurePrediction;
        private BigDecimal confidence;
        private String model;
        private BigDecimal rSquared;
        private Integer periodsAhead;
        private LocalDateTime predictionTime;
        private Integer dataPoints;
        private String error;
    }
    
    @Data
    @Builder
    public static class TrendPrediction {
        private String trend; // BULLISH, BEARISH, NEUTRAL
        private BigDecimal strength; // 0-1
        private BigDecimal confidence;
        private String reason;
        private BigDecimal supportLevel;
        private BigDecimal resistanceLevel;
    }
    
    @Data
    @Builder
    public static class VolatilityPrediction {
        private BigDecimal volatility;
        private String classification; // LOW, MEDIUM, HIGH
        private BigDecimal confidence;
        private Integer period;
        private BigDecimal averageReturn;
        private BigDecimal maxDrawdown;
    }
    
    @Data
    @Builder
    public static class PatternRecognition {
        private List<String> patterns;
        private BigDecimal confidence;
        private Integer dataPoints;
        private LocalDateTime analysisTime;
    }
    
    @Data
    @Builder
    public static class MLAnalysisResult {
        private PricePrediction pricePrediction;
        private TrendPrediction trendPrediction;
        private VolatilityPrediction volatilityPrediction;
        private PatternRecognition patternRecognition;
        private BigDecimal overallScore;
        private String recommendation;
    }
}