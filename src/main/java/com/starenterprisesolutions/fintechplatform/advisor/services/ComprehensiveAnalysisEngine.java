package com.starenterprisesolutions.fintechplatform.advisor.services;

import com.starenterprisesolutions.fintechplatform.advisor.integration.dtos.AlpacaBarResponse;
import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
public class ComprehensiveAnalysisEngine {
    
    private final MarketDataService marketDataService;
    private final TechnicalIndicatorService technicalIndicatorService;
    private final MLPredictionService mlPredictionService;
    private final AIAdvisorService aiAdvisorService;
    
    @Cacheable(value = "comprehensiveAnalysis", key = "#symbol + #timeframe + #lookbackDays")
    public ComprehensiveAnalysisResult analyzeSymbol(String symbol, String timeframe, 
                                                   Integer lookbackDays, String userRiskProfile) {
        log.info("Starting comprehensive analysis for symbol: {}", symbol);
        
        try {
            // 1. Fetch market data asynchronously
            CompletableFuture<MarketDataService.EnhancedMarketDataDto> marketDataFuture = 
                CompletableFuture.supplyAsync(() -> 
                    marketDataService.getMarketData(symbol, timeframe, lookbackDays));
            
            // 2. Get market data and validate
            MarketDataService.EnhancedMarketDataDto marketData = marketDataFuture.get();
            
            if (marketData.getBars().isEmpty()) {
                return createErrorResult(symbol, "No market data available");
            }
            
            // 3. Run parallel analysis
            List<CompletableFuture<Void>> analysisFutures = new ArrayList<>();
            
            AnalysisContext context = new AnalysisContext();
            
            // Technical analysis
            analysisFutures.add(CompletableFuture.runAsync(() -> {
                context.technicalAnalysis = technicalIndicatorService.performComprehensiveAnalysis(marketData.getBars());
            }));
            
            // ML analysis
            analysisFutures.add(CompletableFuture.runAsync(() -> {
                context.mlAnalysis = mlPredictionService.performComprehensiveAnalysis(marketData.getBars());
            }));
            
            // Risk analysis
            analysisFutures.add(CompletableFuture.runAsync(() -> {
                context.riskMetrics = calculateRiskMetrics(marketData.getBars());
            }));
            
            // Market sentiment analysis
            analysisFutures.add(CompletableFuture.runAsync(() -> {
                context.marketSentiment = analyzeMarketSentiment(marketData);
            }));
            
            // Wait for all analyses to complete
            CompletableFuture.allOf(analysisFutures.toArray(new CompletableFuture[0])).get();
            
            // 4. Generate comprehensive score
            BigDecimal comprehensiveScore = calculateComprehensiveScore(context);
            
            // 5. Generate investment signals
            List<InvestmentSignal> signals = generateInvestmentSignals(context, marketData);
            
            // 6. Create actionable recommendations
            List<String> recommendations = generateRecommendations(context, userRiskProfile);
            
            return ComprehensiveAnalysisResult.builder()
                .symbol(symbol)
                .analysisTime(LocalDateTime.now())
                .marketData(marketData)
                .technicalAnalysis(context.technicalAnalysis)
                .mlAnalysis(context.mlAnalysis)
                .riskMetrics(context.riskMetrics)
                .marketSentiment(context.marketSentiment)
                .comprehensiveScore(comprehensiveScore)
                .scoreExplanation(explainScore(comprehensiveScore, context))
                .investmentSignals(signals)
                .recommendations(recommendations)
                .confidence(calculateOverallConfidence(context))
                .dataQuality(marketData.getDataQuality())
                .disclaimer("This analysis is for educational purposes only and does not constitute financial advice.")
                .build();
                
        } catch (Exception e) {
            log.error("Error in comprehensive analysis for symbol: {}", symbol, e);
            return createErrorResult(symbol, "Analysis failed: " + e.getMessage());
        }
    }
    
    public PortfolioAnalysisResult analyzePortfolio(List<String> symbols, Map<String, BigDecimal> weights,
                                                   String userRiskProfile) {
        log.info("Starting comprehensive portfolio analysis for {} symbols", symbols.size());
        
        try {
            List<CompletableFuture<ComprehensiveAnalysisResult>> futures = symbols.stream()
                .map(symbol -> CompletableFuture.supplyAsync(() -> 
                    analyzeSymbol(symbol, "1Day", 90, userRiskProfile)))
                .toList();
            
            List<ComprehensiveAnalysisResult> symbolAnalyses = futures.stream()
                .map(CompletableFuture::join)
                .toList();
            
            // Calculate portfolio metrics
            BigDecimal portfolioRisk = calculatePortfolioRisk(symbolAnalyses, weights);
            BigDecimal diversificationScore = calculateDiversificationScore(symbolAnalyses);
            BigDecimal expectedReturn = calculateExpectedReturn(symbolAnalyses, weights);
            
            // Generate portfolio-level recommendations
            List<String> portfolioRecommendations = generatePortfolioRecommendations(
                symbolAnalyses, weights, userRiskProfile);
            
            return PortfolioAnalysisResult.builder()
                .analysisTime(LocalDateTime.now())
                .symbols(symbols)
                .weights(weights)
                .symbolAnalyses(symbolAnalyses)
                .portfolioRisk(portfolioRisk)
                .diversificationScore(diversificationScore)
                .expectedReturn(expectedReturn)
                .sharpeRatioEstimate(calculateSharpeRatio(expectedReturn, portfolioRisk))
                .recommendations(portfolioRecommendations)
                .rebalancingNeeded(assessRebalancingNeed(weights, symbolAnalyses))
                .build();
                
        } catch (Exception e) {
            log.error("Error in portfolio analysis", e);
            throw new RuntimeException("Portfolio analysis failed", e);
        }
    }
    
    // Helper methods
    private RiskMetrics calculateRiskMetrics(List<AlpacaBarResponse.Bar> bars) {
        if (bars.size() < 20) {
            return RiskMetrics.builder()
                .volatility(BigDecimal.valueOf(0.15))
                .maxDrawdown(BigDecimal.valueOf(0.05))
                .valueAtRisk(BigDecimal.valueOf(0.02))
                .classification("MEDIUM")
                .build();
        }
        
        // Calculate returns
        List<BigDecimal> returns = new ArrayList<>();
        for (int i = 1; i < bars.size(); i++) {
            BigDecimal current = bars.get(i).getClose();
            BigDecimal previous = bars.get(i - 1).getClose();
            BigDecimal returnValue = current.subtract(previous).divide(previous, 6, RoundingMode.HALF_UP);
            returns.add(returnValue);
        }
        
        // Calculate volatility (standard deviation)
        BigDecimal mean = returns.stream()
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .divide(BigDecimal.valueOf(returns.size()), 6, RoundingMode.HALF_UP);
        
        BigDecimal variance = returns.stream()
            .map(ret -> ret.subtract(mean).pow(2))
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .divide(BigDecimal.valueOf(returns.size() - 1), 6, RoundingMode.HALF_UP);
        
        BigDecimal volatility = BigDecimal.valueOf(Math.sqrt(variance.doubleValue()) * Math.sqrt(252));
        
        // Calculate max drawdown
        BigDecimal maxPrice = BigDecimal.ZERO;
        BigDecimal maxDrawdown = BigDecimal.ZERO;
        for (AlpacaBarResponse.Bar bar : bars) {
            maxPrice = maxPrice.max(bar.getClose());
            BigDecimal drawdown = maxPrice.subtract(bar.getClose()).divide(maxPrice, 4, RoundingMode.HALF_UP);
            maxDrawdown = maxDrawdown.max(drawdown);
        }
        
        // Simple VaR calculation (95% confidence)
        returns.sort(BigDecimal::compareTo);
        int varIndex = (int) (returns.size() * 0.05);
        BigDecimal var95 = returns.get(varIndex).abs();
        
        String classification = volatility.doubleValue() < 0.15 ? "LOW" : 
                              volatility.doubleValue() < 0.30 ? "MEDIUM" : "HIGH";
        
        return RiskMetrics.builder()
            .volatility(volatility)
            .maxDrawdown(maxDrawdown)
            .valueAtRisk(var95)
            .classification(classification)
            .build();
    }
    
    private MarketSentiment analyzeMarketSentiment(MarketDataService.EnhancedMarketDataDto marketData) {
        // Simple sentiment analysis based on technical indicators
        String sentiment = "NEUTRAL";
        BigDecimal strength = BigDecimal.valueOf(0.5);
        
        if (marketData.getTechnicalAnalysis() != null) {
            var tech = marketData.getTechnicalAnalysis();
            
            int bullishSignals = 0;
            int bearishSignals = 0;
            int totalSignals = 0;
            
            // RSI signals
            if (tech.getRsi14() != null) {
                totalSignals++;
                if (tech.getRsi14().doubleValue() > 70) bearishSignals++;
                else if (tech.getRsi14().doubleValue() < 30) bullishSignals++;
            }
            
            // SMA crossover signals
            if (tech.getSma20() != null && tech.getSma50() != null) {
                totalSignals++;
                if (tech.getSma20().compareTo(tech.getSma50()) > 0) bullishSignals++;
                else bearishSignals++;
            }
            
            // Determine sentiment
            if (totalSignals > 0) {
                double bullishRatio = (double) bullishSignals / totalSignals;
                if (bullishRatio > 0.6) {
                    sentiment = "BULLISH";
                    strength = BigDecimal.valueOf(bullishRatio);
                } else if (bullishRatio < 0.4) {
                    sentiment = "BEARISH";
                    strength = BigDecimal.valueOf(1.0 - bullishRatio);
                }
            }
        }
        
        return MarketSentiment.builder()
            .sentiment(sentiment)
            .strength(strength)
            .indicators(List.of("Technical indicators", "Volume analysis"))
            .lastUpdated(LocalDateTime.now())
            .build();
    }
    
    private BigDecimal calculateComprehensiveScore(AnalysisContext context) {
        // Weighted scoring system
        double score = 0.0;
        double totalWeight = 0.0;
        
        // Technical analysis weight: 25%
        if (context.technicalAnalysis != null && context.technicalAnalysis.getRsi14() != null) {
            double techScore = calculateTechnicalScore(context.technicalAnalysis);
            score += techScore * 0.25;
            totalWeight += 0.25;
        }
        
        // ML analysis weight: 30%
        if (context.mlAnalysis != null) {
            double mlScore = calculateMLScore(context.mlAnalysis);
            score += mlScore * 0.30;
            totalWeight += 0.30;
        }
        
        // Risk metrics weight: 20%
        if (context.riskMetrics != null) {
            double riskScore = calculateRiskScore(context.riskMetrics);
            score += riskScore * 0.20;
            totalWeight += 0.20;
        }
        
        // Market sentiment weight: 25%
        if (context.marketSentiment != null) {
            double sentimentScore = calculateSentimentScore(context.marketSentiment);
            score += sentimentScore * 0.25;
            totalWeight += 0.25;
        }
        
        if (totalWeight == 0) return BigDecimal.valueOf(0.5);
        
        return BigDecimal.valueOf(score / totalWeight).setScale(2, RoundingMode.HALF_UP);
    }
    
    private double calculateTechnicalScore(TechnicalIndicatorService.TechnicalAnalysisResult tech) {
        // Example scoring logic
        double score = 0.5; // Neutral baseline
        
        if (tech.getRsi14() != null) {
            double rsi = tech.getRsi14().doubleValue();
            if (rsi > 50) score += (rsi - 50) / 100;
            else score -= (50 - rsi) / 100;
        }
        
        return Math.max(0.0, Math.min(1.0, score));
    }
    
    private double calculateMLScore(MLPredictionService.MLAnalysisResult ml) {
        if (ml.getTrendPrediction() != null) {
            return switch (ml.getTrendPrediction().getTrend()) {
                case "BULLISH" -> 0.75;
                case "BEARISH" -> 0.25;
                default -> 0.5;
            };
        }
        return 0.5;
    }
    
    private double calculateRiskScore(RiskMetrics risk) {
        return switch (risk.getClassification()) {
            case "LOW" -> 0.8;
            case "HIGH" -> 0.2;
            default -> 0.5;
        };
    }
    
    private double calculateSentimentScore(MarketSentiment sentiment) {
        return switch (sentiment.getSentiment()) {
            case "BULLISH" -> 0.7 + sentiment.getStrength().doubleValue() * 0.3;
            case "BEARISH" -> 0.3 - sentiment.getStrength().doubleValue() * 0.3;
            default -> 0.5;
        };
    }
    
    private String explainScore(BigDecimal score, AnalysisContext context) {
        double scoreVal = score.doubleValue();
        
        if (scoreVal >= 0.7) {
            return "Strong positive indicators across multiple analysis dimensions";
        } else if (scoreVal >= 0.6) {
            return "Moderately positive outlook with some supporting indicators";
        } else if (scoreVal >= 0.4) {
            return "Mixed signals with neutral to slightly positive bias";
        } else if (scoreVal >= 0.3) {
            return "Cautionary signals with some negative indicators present";
        } else {
            return "Multiple negative indicators suggest heightened caution";
        }
    }
    
    private List<InvestmentSignal> generateInvestmentSignals(AnalysisContext context, 
                                                           MarketDataService.EnhancedMarketDataDto marketData) {
        List<InvestmentSignal> signals = new ArrayList<>();
        
        // Technical signals
        if (context.technicalAnalysis != null) {
            var tech = context.technicalAnalysis;
            
            if (tech.getRsi14() != null) {
                if (tech.getRsi14().doubleValue() < 30) {
                    signals.add(InvestmentSignal.builder()
                        .type("TECHNICAL")
                        .signal("OVERSOLD")
                        .strength(BigDecimal.valueOf(0.8))
                        .description("RSI indicates oversold conditions")
                        .build());
                } else if (tech.getRsi14().doubleValue() > 70) {
                    signals.add(InvestmentSignal.builder()
                        .type("TECHNICAL")
                        .signal("OVERBOUGHT")
                        .strength(BigDecimal.valueOf(0.8))
                        .description("RSI indicates overbought conditions")
                        .build());
                }
            }
        }
        
        return signals;
    }
    
    private List<String> generateRecommendations(AnalysisContext context, String userRiskProfile) {
        List<String> recommendations = new ArrayList<>();
        
        recommendations.add("Consider your risk tolerance and investment timeline");
        recommendations.add("Diversification across multiple assets is recommended");
        recommendations.add("Monitor key technical levels for entry/exit points");
        
        if ("LOW".equals(userRiskProfile)) {
            recommendations.add("Focus on stable, dividend-paying securities");
            recommendations.add("Consider dollar-cost averaging for position building");
        } else if ("HIGH".equals(userRiskProfile)) {
            recommendations.add("May consider higher volatility opportunities");
            recommendations.add("Monitor technical breakouts for momentum plays");
        }
        
        recommendations.add("Always conduct your own research before making investment decisions");
        
        return recommendations;
    }
    
    private BigDecimal calculateOverallConfidence(AnalysisContext context) {
        // Calculate confidence based on data availability and consistency
        double confidence = 0.5;
        
        if (context.technicalAnalysis != null) confidence += 0.2;
        if (context.mlAnalysis != null) confidence += 0.2;
        if (context.riskMetrics != null) confidence += 0.1;
        
        return BigDecimal.valueOf(Math.min(0.95, confidence)).setScale(2, RoundingMode.HALF_UP);
    }
    
    private ComprehensiveAnalysisResult createErrorResult(String symbol, String error) {
        return ComprehensiveAnalysisResult.builder()
            .symbol(symbol)
            .analysisTime(LocalDateTime.now())
            .comprehensiveScore(BigDecimal.valueOf(0.5))
            .scoreExplanation("Analysis unavailable: " + error)
            .investmentSignals(List.of())
            .recommendations(List.of("Unable to provide analysis at this time"))
            .confidence(BigDecimal.valueOf(0.1))
            .dataQuality("NO_DATA")
            .disclaimer("Analysis failed - please try again later")
            .build();
    }
    
    // Portfolio analysis helper methods
    private BigDecimal calculatePortfolioRisk(List<ComprehensiveAnalysisResult> analyses, Map<String, BigDecimal> weights) {
        // Simplified portfolio risk calculation
        BigDecimal totalRisk = BigDecimal.ZERO;
        
        for (ComprehensiveAnalysisResult analysis : analyses) {
            if (analysis.getRiskMetrics() != null) {
                BigDecimal weight = weights.getOrDefault(analysis.getSymbol(), BigDecimal.valueOf(1.0));
                BigDecimal weightedRisk = analysis.getRiskMetrics().getVolatility().multiply(weight);
                totalRisk = totalRisk.add(weightedRisk);
            }
        }
        
        return totalRisk.divide(BigDecimal.valueOf(analyses.size()), 4, RoundingMode.HALF_UP);
    }
    
    private BigDecimal calculateDiversificationScore(List<ComprehensiveAnalysisResult> analyses) {
        // Simple diversification score based on symbol count and correlation (simplified)
        if (analyses.size() == 1) return BigDecimal.valueOf(0.2);
        if (analyses.size() <= 5) return BigDecimal.valueOf(0.6);
        if (analyses.size() <= 10) return BigDecimal.valueOf(0.8);
        return BigDecimal.valueOf(0.9);
    }
    
    private BigDecimal calculateExpectedReturn(List<ComprehensiveAnalysisResult> analyses, Map<String, BigDecimal> weights) {
        // Simplified expected return calculation
        return BigDecimal.valueOf(0.08); // Placeholder 8% expected return
    }
    
    private BigDecimal calculateSharpeRatio(BigDecimal expectedReturn, BigDecimal risk) {
        if (risk.compareTo(BigDecimal.ZERO) == 0) return BigDecimal.ZERO;
        
        BigDecimal riskFreeRate = BigDecimal.valueOf(0.02); // Assume 2% risk-free rate
        return expectedReturn.subtract(riskFreeRate).divide(risk, 4, RoundingMode.HALF_UP);
    }
    
    private List<String> generatePortfolioRecommendations(List<ComprehensiveAnalysisResult> analyses, 
                                                         Map<String, BigDecimal> weights, 
                                                         String userRiskProfile) {
        List<String> recommendations = new ArrayList<>();
        
        recommendations.add("Review portfolio allocation quarterly");
        recommendations.add("Consider rebalancing when weights drift more than 5%");
        recommendations.add("Monitor correlation between holdings");
        
        return recommendations;
    }
    
    private boolean assessRebalancingNeed(Map<String, BigDecimal> weights, List<ComprehensiveAnalysisResult> analyses) {
        // Simple rebalancing check - in practice, this would be more sophisticated
        return false; // Placeholder
    }
    
    // Data classes
    private static class AnalysisContext {
        TechnicalIndicatorService.TechnicalAnalysisResult technicalAnalysis;
        MLPredictionService.MLAnalysisResult mlAnalysis;
        RiskMetrics riskMetrics;
        MarketSentiment marketSentiment;
    }
    
    @Data
    @Builder
    public static class RiskMetrics {
        private BigDecimal volatility;
        private BigDecimal maxDrawdown;
        private BigDecimal valueAtRisk;
        private String classification;
    }
    
    @Data
    @Builder
    public static class MarketSentiment {
        private String sentiment;
        private BigDecimal strength;
        private List<String> indicators;
        private LocalDateTime lastUpdated;
    }
    
    @Data
    @Builder
    public static class InvestmentSignal {
        private String type;
        private String signal;
        private BigDecimal strength;
        private String description;
    }
    
    @Data
    @Builder
    public static class ComprehensiveAnalysisResult {
        private String symbol;
        private LocalDateTime analysisTime;
        private MarketDataService.EnhancedMarketDataDto marketData;
        private TechnicalIndicatorService.TechnicalAnalysisResult technicalAnalysis;
        private MLPredictionService.MLAnalysisResult mlAnalysis;
        private RiskMetrics riskMetrics;
        private MarketSentiment marketSentiment;
        private BigDecimal comprehensiveScore;
        private String scoreExplanation;
        private List<InvestmentSignal> investmentSignals;
        private List<String> recommendations;
        private BigDecimal confidence;
        private String dataQuality;
        private String disclaimer;
    }
    
    @Data
    @Builder
    public static class PortfolioAnalysisResult {
        private LocalDateTime analysisTime;
        private List<String> symbols;
        private Map<String, BigDecimal> weights;
        private List<ComprehensiveAnalysisResult> symbolAnalyses;
        private BigDecimal portfolioRisk;
        private BigDecimal diversificationScore;
        private BigDecimal expectedReturn;
        private BigDecimal sharpeRatioEstimate;
        private List<String> recommendations;
        private Boolean rebalancingNeeded;
    }
}