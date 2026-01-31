package com.starenterprisesolutions.fintechplatform.advisor.services;

import com.starenterprisesolutions.fintechplatform.advisor.domain.AlertRule;
import com.starenterprisesolutions.fintechplatform.advisor.domain.AlertRuleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
public class AlertSchedulerService {
    
    private final AlertRuleRepository alertRuleRepository;
    private final MarketDataService marketDataService;
    private final NotificationService notificationService;
    
    @Scheduled(fixedRate = 60000) // Run every minute
    @Transactional
    public void processAlerts() {
        log.debug("Processing intelligent alerts");
        
        try {
            List<AlertRule> activeRules = alertRuleRepository.findAllActiveRules();
            log.info("Found {} active alert rules to process", activeRules.size());
            
            // Process alerts in parallel for better performance
            List<CompletableFuture<Void>> futures = activeRules.stream()
                .map(this::processAlertAsync)
                .toList();
                
            // Wait for all processing to complete
            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]))
                .join();
                
        } catch (Exception e) {
            log.error("Error processing alerts", e);
        }
    }
    
    private CompletableFuture<Void> processAlertAsync(AlertRule rule) {
        return CompletableFuture.runAsync(() -> {
            try {
                processAlert(rule);
            } catch (Exception e) {
                log.error("Error processing alert rule {}: {}", rule.getRuleId(), e.getMessage(), e);
            }
        });
    }
    
    private void processAlert(AlertRule rule) {
        // Check if rule can be triggered (cooldown period)
        if (!rule.canTrigger()) {
            return;
        }
        
        // Get current market data for the symbol
        var marketData = marketDataService.getMarketData(rule.getSymbol(), rule.getTimeframe(), 1);
        
        // Check if alert condition is met
        boolean shouldTrigger = evaluateAlertCondition(rule, marketData);
        
        if (shouldTrigger) {
            triggerAlert(rule, marketData);
        }
    }
    
    private boolean evaluateAlertCondition(AlertRule rule, MarketDataService.EnhancedMarketDataDto marketData) {
        try {
            BigDecimal currentValue = getCurrentIndicatorValue(rule, marketData);
            
            if (currentValue == null) {
                log.warn("Could not get current value for rule {}", rule.getRuleId());
                return false;
            }
            
            return switch (rule.getCondition()) {
                case ABOVE -> currentValue.compareTo(rule.getThresholdValue()) > 0;
                case BELOW -> currentValue.compareTo(rule.getThresholdValue()) < 0;
                case EQUALS -> currentValue.compareTo(rule.getThresholdValue()) == 0;
                case CROSSES_UP -> evaluateCrossUp(rule, currentValue, marketData);
                case CROSSES_DOWN -> evaluateCrossDown(rule, currentValue, marketData);
            };
            
        } catch (Exception e) {
            log.error("Error evaluating alert condition for rule {}: {}", rule.getRuleId(), e.getMessage());
            return false;
        }
    }
    
    private BigDecimal getCurrentIndicatorValue(AlertRule rule, MarketDataService.EnhancedMarketDataDto marketData) {
        return switch (rule.getRuleType()) {
            case RSI_BELOW, RSI_ABOVE -> calculateRSI(marketData);
            case PRICE_BELOW, PRICE_ABOVE -> getCurrentPrice(marketData);
            case SMA_CROSS_UP, SMA_CROSS_DOWN -> calculateSMA(marketData, 20); // Default to SMA20
            case VOLUME_SPIKE -> calculateVolumeRatio(marketData);
            case MACD_BULLISH, MACD_BEARISH -> calculateMACD(marketData);
            default -> null;
        };
    }
    
    private boolean evaluateCrossUp(AlertRule rule, BigDecimal currentValue, MarketDataService.EnhancedMarketDataDto marketData) {
        // TODO: Implement cross-up logic by comparing with previous values
        return false;
    }
    
    private boolean evaluateCrossDown(AlertRule rule, BigDecimal currentValue, MarketDataService.EnhancedMarketDataDto marketData) {
        // TODO: Implement cross-down logic by comparing with previous values
        return false;
    }
    
    private BigDecimal calculateRSI(MarketDataService.EnhancedMarketDataDto marketData) {
        if (marketData.getTechnicalAnalysis() != null && marketData.getTechnicalAnalysis().getRsi14() != null) {
            return marketData.getTechnicalAnalysis().getRsi14();
        }
        return BigDecimal.valueOf(50); // Placeholder
    }
    
    private BigDecimal getCurrentPrice(MarketDataService.EnhancedMarketDataDto marketData) {
        if (marketData.getCurrentQuote() != null && marketData.getCurrentQuote().getMidPrice() != null) {
            return marketData.getCurrentQuote().getMidPrice();
        }
        if (!marketData.getBars().isEmpty()) {
            return marketData.getBars().get(marketData.getBars().size() - 1).getClose();
        }
        return BigDecimal.valueOf(100); // Placeholder
    }
    
    private BigDecimal calculateSMA(MarketDataService.EnhancedMarketDataDto marketData, int period) {
        if (marketData.getTechnicalAnalysis() != null) {
            return switch (period) {
                case 20 -> marketData.getTechnicalAnalysis().getSma20();
                case 50 -> marketData.getTechnicalAnalysis().getSma50();
                case 200 -> marketData.getTechnicalAnalysis().getSma200();
                default -> null;
            };
        }
        return BigDecimal.valueOf(100); // Placeholder
    }
    
    private BigDecimal calculateVolumeRatio(MarketDataService.EnhancedMarketDataDto marketData) {
        // Calculate volume ratio from recent bars
        if (marketData.getBars().size() >= 2) {
            var bars = marketData.getBars();
            var currentVolume = bars.get(bars.size() - 1).getVolume();
            var previousVolume = bars.get(bars.size() - 2).getVolume();
            if (previousVolume > 0) {
                return BigDecimal.valueOf((double) currentVolume / previousVolume);
            }
        }
        return BigDecimal.valueOf(1.0); // Placeholder
    }
    
    private BigDecimal calculateMACD(MarketDataService.EnhancedMarketDataDto marketData) {
        if (marketData.getTechnicalAnalysis() != null && marketData.getTechnicalAnalysis().getMacd() != null) {
            return marketData.getTechnicalAnalysis().getMacd().getMacdLine();
        }
        return BigDecimal.valueOf(0); // Placeholder
    }
    
    @Transactional
    private void triggerAlert(AlertRule rule, MarketDataService.EnhancedMarketDataDto marketData) {
        log.info("Triggering alert rule {} for user {} on symbol {}", 
            rule.getRuleId(), rule.getUserId(), rule.getSymbol());
        
        // Mark alert as triggered
        rule.markTriggered();
        alertRuleRepository.save(rule);
        
        // Send notifications
        rule.getDeliveryMethods().forEach(method -> {
            try {
                notificationService.sendAlert(rule, method, marketData);
            } catch (Exception e) {
                log.error("Failed to send alert via {}: {}", method, e.getMessage());
            }
        });
    }
}