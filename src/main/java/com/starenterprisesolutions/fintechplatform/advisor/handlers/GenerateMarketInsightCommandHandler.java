package com.starenterprisesolutions.fintechplatform.advisor.handlers;

import com.starenterprisesolutions.fintechplatform.advisor.commands.GenerateMarketInsightCommand;
import com.starenterprisesolutions.fintechplatform.advisor.domain.*;
import com.starenterprisesolutions.fintechplatform.advisor.dtos.MarketInsightResponseDto;
import com.starenterprisesolutions.fintechplatform.advisor.services.MarketDataService;
import com.starenterprisesolutions.fintechplatform.advisor.services.AIAdvisorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
@Slf4j
public class GenerateMarketInsightCommandHandler {
    
    private final InsightRepository insightRepository;
    private final MarketDataService marketDataService;
    private final AIAdvisorService aiAdvisorService;
    
    @Transactional
    public MarketInsightResponseDto handle(GenerateMarketInsightCommand command) {
        log.info("Generating market insight for symbol: {} for user: {}", command.getSymbol(), command.getUserId());
        
        // Check for recent insights to avoid duplicate processing
        var recentInsights = insightRepository.findRecentInsightsBySymbolAndType(
            command.getSymbol(), 
            Insight.InsightType.MARKET_SNAPSHOT, 
            LocalDateTime.now().minusMinutes(30)
        );
        
        if (!recentInsights.isEmpty()) {
            log.info("Using recent insight for symbol: {}", command.getSymbol());
            return buildResponseFromInsight(recentInsights.get(0));
        }
        
        // Fetch enhanced market data
        var marketData = marketDataService.getMarketData(command.getSymbol(), command.getTimeframe(), command.getLookbackDays());
        
        // Generate AI insights
        var aiInsight = aiAdvisorService.generateMarketInsight(marketData, command.getUserContext());
        
        // Save insight to database
        Insight insight = Insight.builder()
            .userId(command.getUserId())
            .symbol(command.getSymbol())
            .insightType(Insight.InsightType.MARKET_SNAPSHOT)
            .title("Market Analysis for " + command.getSymbol())
            .summary(aiInsight.getSummary())
            .detailedAnalysis(aiInsight.getDetailedAnalysis())
            .scenarios(aiInsight.getScenariosJson())
            .indicatorsData(aiInsight.getIndicatorsJson())
            .riskLevel(parseRiskLevel(aiInsight.getRiskLevel()))
            .riskReasons(aiInsight.getRiskReasonsJson())
            .confidenceScore(aiInsight.getConfidenceScore())
            .expiresAt(LocalDateTime.now().plusHours(4)) // Market insights expire in 4 hours
            .build();
            
        insight = insightRepository.save(insight);
        
        log.info("Market insight generated and saved with ID: {} for symbol: {}", insight.getInsightId(), command.getSymbol());
        
        return buildResponseFromInsight(insight);
    }
    
    private MarketInsightResponseDto buildResponseFromInsight(Insight insight) {
        // Convert stored insight back to response DTO
        // This would involve parsing the JSON fields and building the response
        return MarketInsightResponseDto.builder()
            .symbol(insight.getSymbol())
            .generatedAt(insight.getGeneratedAt())
            .confidence(insight.getConfidenceScore())
            .build();
    }
    
    private Insight.RiskLevel parseRiskLevel(String riskLevel) {
        try {
            return Insight.RiskLevel.valueOf(riskLevel.toUpperCase());
        } catch (Exception e) {
            return Insight.RiskLevel.MEDIUM;
        }
    }
}