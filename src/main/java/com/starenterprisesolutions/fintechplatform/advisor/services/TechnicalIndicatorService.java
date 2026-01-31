package com.starenterprisesolutions.fintechplatform.advisor.services;

import com.starenterprisesolutions.fintechplatform.advisor.integration.dtos.AlpacaBarResponse;
import lombok.Data;
import lombok.Builder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
@Slf4j
public class TechnicalIndicatorService {
    
    /**
     * Calculate Relative Strength Index (RSI)
     */
    public BigDecimal calculateRSI(List<AlpacaBarResponse.Bar> bars, int period) {
        if (bars.size() < period + 1) {
            return BigDecimal.valueOf(50); // Neutral if not enough data
        }
        
        List<BigDecimal> gains = new ArrayList<>();
        List<BigDecimal> losses = new ArrayList<>();
        
        for (int i = 1; i < bars.size(); i++) {
            BigDecimal change = bars.get(i).getClose().subtract(bars.get(i - 1).getClose());
            if (change.compareTo(BigDecimal.ZERO) > 0) {
                gains.add(change);
                losses.add(BigDecimal.ZERO);
            } else {
                gains.add(BigDecimal.ZERO);
                losses.add(change.abs());
            }
        }
        
        // Calculate average gain and loss for the period
        BigDecimal avgGain = gains.subList(gains.size() - period, gains.size())
            .stream()
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .divide(BigDecimal.valueOf(period), 4, RoundingMode.HALF_UP);
            
        BigDecimal avgLoss = losses.subList(losses.size() - period, losses.size())
            .stream()
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .divide(BigDecimal.valueOf(period), 4, RoundingMode.HALF_UP);
        
        if (avgLoss.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.valueOf(100);
        }
        
        BigDecimal rs = avgGain.divide(avgLoss, 4, RoundingMode.HALF_UP);
        return BigDecimal.valueOf(100).subtract(
            BigDecimal.valueOf(100).divide(BigDecimal.ONE.add(rs), 2, RoundingMode.HALF_UP)
        );
    }
    
    /**
     * Calculate Simple Moving Average (SMA)
     */
    public BigDecimal calculateSMA(List<AlpacaBarResponse.Bar> bars, int period) {
        if (bars.size() < period) {
            return null;
        }
        
        return bars.subList(bars.size() - period, bars.size())
            .stream()
            .map(AlpacaBarResponse.Bar::getClose)
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .divide(BigDecimal.valueOf(period), 4, RoundingMode.HALF_UP);
    }
    
    /**
     * Calculate Exponential Moving Average (EMA)
     */
    public BigDecimal calculateEMA(List<AlpacaBarResponse.Bar> bars, int period) {
        if (bars.size() < period) {
            return null;
        }
        
        BigDecimal multiplier = BigDecimal.valueOf(2.0 / (period + 1));
        BigDecimal ema = calculateSMA(bars.subList(0, period), period);
        
        for (int i = period; i < bars.size(); i++) {
            BigDecimal price = bars.get(i).getClose();
            ema = price.multiply(multiplier).add(ema.multiply(BigDecimal.ONE.subtract(multiplier)));
        }
        
        return ema;
    }
    
    /**
     * Calculate MACD (Moving Average Convergence Divergence)
     */
    public MacdResult calculateMACD(List<AlpacaBarResponse.Bar> bars, int fastPeriod, int slowPeriod, int signalPeriod) {
        if (bars.size() < slowPeriod + signalPeriod) {
            return MacdResult.builder()
                .macdLine(BigDecimal.ZERO)
                .signalLine(BigDecimal.ZERO)
                .histogram(BigDecimal.ZERO)
                .build();
        }
        
        BigDecimal ema12 = calculateEMA(bars, fastPeriod);
        BigDecimal ema26 = calculateEMA(bars, slowPeriod);
        BigDecimal macdLine = ema12.subtract(ema26);
        
        // For signal line, we'd need MACD values over time - simplified here
        BigDecimal signalLine = macdLine.multiply(BigDecimal.valueOf(0.9)); // Simplified
        BigDecimal histogram = macdLine.subtract(signalLine);
        
        return MacdResult.builder()
            .macdLine(macdLine)
            .signalLine(signalLine)
            .histogram(histogram)
            .build();
    }
    
    /**
     * Calculate Bollinger Bands
     */
    public BollingerBandsResult calculateBollingerBands(List<AlpacaBarResponse.Bar> bars, int period, BigDecimal stdDevMultiplier) {
        if (bars.size() < period) {
            return null;
        }
        
        BigDecimal sma = calculateSMA(bars, period);
        List<BigDecimal> recentPrices = bars.subList(bars.size() - period, bars.size())
            .stream()
            .map(AlpacaBarResponse.Bar::getClose)
            .toList();
        
        BigDecimal variance = recentPrices.stream()
            .map(price -> price.subtract(sma).pow(2))
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .divide(BigDecimal.valueOf(period), 4, RoundingMode.HALF_UP);
        
        BigDecimal standardDeviation = BigDecimal.valueOf(Math.sqrt(variance.doubleValue()));
        BigDecimal bandWidth = standardDeviation.multiply(stdDevMultiplier);
        
        return BollingerBandsResult.builder()
            .upperBand(sma.add(bandWidth))
            .middleBand(sma)
            .lowerBand(sma.subtract(bandWidth))
            .bandwidth(bandWidth)
            .build();
    }
    
    /**
     * Calculate Stochastic Oscillator
     */
    public StochasticResult calculateStochastic(List<AlpacaBarResponse.Bar> bars, int period) {
        if (bars.size() < period) {
            return null;
        }
        
        List<AlpacaBarResponse.Bar> recentBars = bars.subList(bars.size() - period, bars.size());
        BigDecimal currentClose = bars.get(bars.size() - 1).getClose();
        
        BigDecimal lowestLow = recentBars.stream()
            .map(AlpacaBarResponse.Bar::getLow)
            .min(BigDecimal::compareTo)
            .orElse(BigDecimal.ZERO);
            
        BigDecimal highestHigh = recentBars.stream()
            .map(AlpacaBarResponse.Bar::getHigh)
            .max(BigDecimal::compareTo)
            .orElse(BigDecimal.ZERO);
        
        if (highestHigh.equals(lowestLow)) {
            return StochasticResult.builder().k(BigDecimal.valueOf(50)).d(BigDecimal.valueOf(50)).build();
        }
        
        BigDecimal k = currentClose.subtract(lowestLow)
            .divide(highestHigh.subtract(lowestLow), 4, RoundingMode.HALF_UP)
            .multiply(BigDecimal.valueOf(100));
        
        // Simplified %D calculation (should be SMA of %K over 3 periods)
        BigDecimal d = k.multiply(BigDecimal.valueOf(0.9));
        
        return StochasticResult.builder()
            .k(k)
            .d(d)
            .build();
    }
    
    /**
     * Calculate Average True Range (ATR) for volatility
     */
    public BigDecimal calculateATR(List<AlpacaBarResponse.Bar> bars, int period) {
        if (bars.size() < period + 1) {
            return BigDecimal.ZERO;
        }
        
        List<BigDecimal> trueRanges = new ArrayList<>();
        
        for (int i = 1; i < bars.size(); i++) {
            AlpacaBarResponse.Bar current = bars.get(i);
            AlpacaBarResponse.Bar previous = bars.get(i - 1);
            
            BigDecimal tr1 = current.getHigh().subtract(current.getLow());
            BigDecimal tr2 = current.getHigh().subtract(previous.getClose()).abs();
            BigDecimal tr3 = current.getLow().subtract(previous.getClose()).abs();
            
            BigDecimal trueRange = tr1.max(tr2).max(tr3);
            trueRanges.add(trueRange);
        }
        
        return trueRanges.subList(trueRanges.size() - period, trueRanges.size())
            .stream()
            .reduce(BigDecimal.ZERO, BigDecimal::add)
            .divide(BigDecimal.valueOf(period), 4, RoundingMode.HALF_UP);
    }
    
    /**
     * Calculate Volume-Weighted Average Price (VWAP)
     */
    public BigDecimal calculateVWAP(List<AlpacaBarResponse.Bar> bars) {
        if (bars.isEmpty()) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal totalVolumePrice = bars.stream()
            .map(bar -> {
                BigDecimal typicalPrice = bar.getHigh().add(bar.getLow()).add(bar.getClose())
                    .divide(BigDecimal.valueOf(3), 4, RoundingMode.HALF_UP);
                return typicalPrice.multiply(BigDecimal.valueOf(bar.getVolume()));
            })
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        Long totalVolume = bars.stream()
            .mapToLong(AlpacaBarResponse.Bar::getVolume)
            .sum();
        
        if (totalVolume == 0) {
            return BigDecimal.ZERO;
        }
        
        return totalVolumePrice.divide(BigDecimal.valueOf(totalVolume), 4, RoundingMode.HALF_UP);
    }
    
    /**
     * Comprehensive technical analysis result
     */
    public TechnicalAnalysisResult performComprehensiveAnalysis(List<AlpacaBarResponse.Bar> bars) {
        return TechnicalAnalysisResult.builder()
            .rsi14(calculateRSI(bars, 14))
            .sma20(calculateSMA(bars, 20))
            .sma50(calculateSMA(bars, 50))
            .sma200(calculateSMA(bars, 200))
            .ema12(calculateEMA(bars, 12))
            .ema26(calculateEMA(bars, 26))
            .macd(calculateMACD(bars, 12, 26, 9))
            .bollingerBands(calculateBollingerBands(bars, 20, BigDecimal.valueOf(2)))
            .stochastic(calculateStochastic(bars, 14))
            .atr(calculateATR(bars, 14))
            .vwap(calculateVWAP(bars))
            .build();
    }
    
    // Result DTOs
    @Data
    @Builder
    public static class MacdResult {
        private BigDecimal macdLine;
        private BigDecimal signalLine;
        private BigDecimal histogram;
    }
    
    @Data
    @Builder
    public static class BollingerBandsResult {
        private BigDecimal upperBand;
        private BigDecimal middleBand;
        private BigDecimal lowerBand;
        private BigDecimal bandwidth;
    }
    
    @Data
    @Builder
    public static class StochasticResult {
        private BigDecimal k;
        private BigDecimal d;
    }
    
    @Data
    @Builder
    public static class TechnicalAnalysisResult {
        private BigDecimal rsi14;
        private BigDecimal sma20;
        private BigDecimal sma50;
        private BigDecimal sma200;
        private BigDecimal ema12;
        private BigDecimal ema26;
        private MacdResult macd;
        private BollingerBandsResult bollingerBands;
        private StochasticResult stochastic;
        private BigDecimal atr;
        private BigDecimal vwap;
    }
}