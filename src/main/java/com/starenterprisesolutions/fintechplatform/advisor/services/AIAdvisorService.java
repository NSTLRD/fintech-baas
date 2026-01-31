package com.starenterprisesolutions.fintechplatform.advisor.services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.starenterprisesolutions.fintechplatform.advisor.commands.GenerateMarketInsightCommand;
import com.starenterprisesolutions.fintechplatform.advisor.integration.OpenAIChatClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AIAdvisorService {
    
    private final OpenAIChatClient openAIChatClient;
    private final ObjectMapper objectMapper;
    
    public AIInsightDto generateMarketInsight(MarketDataService.EnhancedMarketDataDto marketData, 
                                            GenerateMarketInsightCommand.UserContext userContext) {
        log.info("Generating AI insight for symbol: {}", marketData.getSymbol());
        
        try {
            String prompt = buildMarketAnalysisPrompt(marketData, userContext);
            String systemPrompt = getSystemPrompt();
            
            String aiResponse = openAIChatClient.callWithSystemMessage(prompt, systemPrompt);
            
            return parseAIResponse(aiResponse, marketData);
            
        } catch (Exception e) {
            log.error("Error generating AI insight for symbol: {}", marketData.getSymbol(), e);
            return createFallbackInsight(marketData, "AI analysis temporarily unavailable");
        }
    }
    
    public AIInsightDto generatePortfolioInsight(List<Object> positions, 
                                               GenerateMarketInsightCommand.UserContext userContext) {
        log.info("Generating portfolio AI insight");
        
        try {
            String prompt = buildPortfolioAnalysisPrompt(positions, userContext);
            String systemPrompt = getPortfolioSystemPrompt();
            
            String aiResponse = openAIChatClient.callWithSystemMessage(prompt, systemPrompt);
            
            return parsePortfolioAIResponse(aiResponse);
            
        } catch (Exception e) {
            log.error("Error generating portfolio AI insight", e);
            return createFallbackPortfolioInsight("Portfolio analysis temporarily unavailable");
        }
    }
    
    public String generateChatResponse(String userMessage, String context) {
        log.debug("Generating chat response for user message");
        
        try {
            String prompt = buildChatPrompt(userMessage, context);
            String systemPrompt = getChatSystemPrompt();
            
            return openAIChatClient.callWithSystemMessage(prompt, systemPrompt);
            
        } catch (Exception e) {
            log.error("Error generating chat response", e);
            return "I'm having trouble processing your request right now. Please try again in a moment. Remember, this is educational content only and not financial advice.";
        }
    }
    
    private String buildMarketAnalysisPrompt(MarketDataService.EnhancedMarketDataDto marketData, 
                                           GenerateMarketInsightCommand.UserContext userContext) {
        StringBuilder prompt = new StringBuilder();
        
        prompt.append("Analyze the following market data for ").append(marketData.getSymbol()).append(":\n\n");
        
        // Add technical indicators if available
        if (marketData.getTechnicalAnalysis() != null) {
            var tech = marketData.getTechnicalAnalysis();
            prompt.append("Technical Indicators:\n");
            if (tech.getRsi14() != null) prompt.append("- RSI (14): ").append(tech.getRsi14()).append("\n");
            if (tech.getSma20() != null) prompt.append("- SMA (20): ").append(tech.getSma20()).append("\n");
            if (tech.getSma50() != null) prompt.append("- SMA (50): ").append(tech.getSma50()).append("\n");
            if (tech.getVwap() != null) prompt.append("- VWAP: ").append(tech.getVwap()).append("\n");
            prompt.append("\n");
        }
        
        // Add ML predictions if available
        if (marketData.getMlAnalysis() != null) {
            var ml = marketData.getMlAnalysis();
            prompt.append("ML Analysis:\n");
            if (ml.getTrendPrediction() != null) {
                prompt.append("- Trend: ").append(ml.getTrendPrediction().getTrend()).append("\n");
            }
            if (ml.getVolatilityPrediction() != null) {
                prompt.append("- Volatility: ").append(ml.getVolatilityPrediction().getClassification()).append("\n");
            }
            prompt.append("\n");
        }
        
        // Add user context
        if (userContext != null) {
            prompt.append("User Profile:\n");
            prompt.append("- Risk Profile: ").append(userContext.getRiskProfile()).append("\n");
            prompt.append("- Investment Horizon: ").append(userContext.getHorizon()).append("\n");
            if (userContext.getGoal() != null) {
                prompt.append("- Goal: ").append(userContext.getGoal()).append("\n");
            }
        }
        
        prompt.append("\nPlease provide:\n");
        prompt.append("1. A brief summary of the current market situation\n");
        prompt.append("2. 2-3 educational scenarios based on the user's risk profile\n");
        prompt.append("3. Risk assessment with specific reasons\n");
        prompt.append("4. Educational considerations (not financial advice)\n");
        
        return prompt.toString();
    }
    
    private String buildPortfolioAnalysisPrompt(List<Object> positions, 
                                              GenerateMarketInsightCommand.UserContext userContext) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("Analyze this portfolio for diversification and educational recommendations:\n\n");
        
        // Add positions data
        prompt.append("Current Holdings:\n");
        positions.forEach(position -> prompt.append("- ").append(position.toString()).append("\n"));
        
        prompt.append("\nUser Profile:\n");
        if (userContext != null) {
            prompt.append("- Risk Profile: ").append(userContext.getRiskProfile()).append("\n");
            prompt.append("- Investment Horizon: ").append(userContext.getHorizon()).append("\n");
        }
        
        return prompt.toString();
    }
    
    private String buildChatPrompt(String userMessage, String context) {
        return String.format("User context: %s\n\nUser question: %s\n\nPlease provide an educational response.", 
                           context != null ? context : "General investment education", userMessage);
    }
    
    private String getSystemPrompt() {
        return "You are a financial education assistant. Your role is to provide educational market analysis and insights. " +
               "IMPORTANT: Always emphasize that your analysis is for educational purposes only and not financial advice. " +
               "Users should conduct their own research and consider consulting with qualified financial advisors. " +
               "Focus on explaining market concepts, technical indicators, and general investment principles. " +
               "Use clear, accessible language and always include appropriate disclaimers.";
    }
    
    private String getPortfolioSystemPrompt() {
        return "You are a portfolio education assistant. Provide educational insights about diversification, " +
               "asset allocation, and portfolio management principles. Always emphasize the importance of " +
               "doing one's own research and consulting qualified professionals for personalized advice.";
    }
    
    private String getChatSystemPrompt() {
        return "You are an educational AI assistant specializing in financial concepts and investment education. " +
               "Help users understand market concepts, terminology, and general principles. " +
               "Never provide specific investment recommendations or financial advice. " +
               "Always encourage users to do their own research and consult qualified professionals.";
    }
    
    private AIInsightDto parseAIResponse(String aiResponse, MarketDataService.EnhancedMarketDataDto marketData) {
        // Simple parsing - in production, you might use more sophisticated NLP
        String[] sections = aiResponse.split("\n\n");
        
        String summary = sections.length > 0 ? sections[0] : "Market analysis available";
        String detailedAnalysis = aiResponse;
        
        // Extract risk level from response (simplified)
        String riskLevel = "MEDIUM";
        if (aiResponse.toLowerCase().contains("high risk") || aiResponse.toLowerCase().contains("volatile")) {
            riskLevel = "HIGH";
        } else if (aiResponse.toLowerCase().contains("low risk") || aiResponse.toLowerCase().contains("stable")) {
            riskLevel = "LOW";
        }
        
        return AIInsightDto.builder()
            .summary(summary)
            .detailedAnalysis(detailedAnalysis)
            .scenariosJson(generateScenariosJson())
            .indicatorsJson(generateIndicatorsJson(marketData))
            .riskLevel(riskLevel)
            .riskReasonsJson(generateRiskReasonsJson(riskLevel))
            .confidenceScore(0.75)
            .build();
    }
    
    private AIInsightDto parsePortfolioAIResponse(String aiResponse) {
        return AIInsightDto.builder()
            .summary("Portfolio analysis completed")
            .detailedAnalysis(aiResponse)
            .scenariosJson("[]")
            .indicatorsJson("{}")
            .riskLevel("MEDIUM")
            .riskReasonsJson("[]")
            .confidenceScore(0.70)
            .build();
    }
    
    private AIInsightDto createFallbackInsight(MarketDataService.EnhancedMarketDataDto marketData, String error) {
        String summary = marketData.getTechnicalAnalysis() != null ? 
            "Technical analysis available for " + marketData.getSymbol() : 
            "Limited analysis available for " + marketData.getSymbol();
            
        return AIInsightDto.builder()
            .summary(summary)
            .detailedAnalysis("Market data analysis is available. " + error + " Please try again later.")
            .scenariosJson("[]")
            .indicatorsJson(generateIndicatorsJson(marketData))
            .riskLevel("MEDIUM")
            .riskReasonsJson("[\"Limited AI analysis available\"]")
            .confidenceScore(0.3)
            .build();
    }
    
    private AIInsightDto createFallbackPortfolioInsight(String error) {
        return AIInsightDto.builder()
            .summary("Portfolio overview available")
            .detailedAnalysis(error + " Basic portfolio data is accessible.")
            .scenariosJson("[]")
            .indicatorsJson("{}")
            .riskLevel("MEDIUM")
            .riskReasonsJson("[\"Limited analysis available\"]")
            .confidenceScore(0.2)
            .build();
    }
    
    private String generateScenariosJson() {
        try {
            return objectMapper.writeValueAsString(List.of(
                new Scenario("Conservative approach", "Consider gradual position building", "MEDIUM"),
                new Scenario("Moderate approach", "Monitor key technical levels", "MEDIUM"),
                new Scenario("Wait and see", "Observe market sentiment before acting", "HIGH")
            ));
        } catch (Exception e) {
            return "[]";
        }
    }
    
    private String generateIndicatorsJson(MarketDataService.EnhancedMarketDataDto marketData) {
        try {
            if (marketData.getTechnicalAnalysis() != null) {
                return objectMapper.writeValueAsString(marketData.getTechnicalAnalysis());
            }
            return "{}";
        } catch (Exception e) {
            return "{}";
        }
    }
    
    private String generateRiskReasonsJson(String riskLevel) {
        try {
            List<String> reasons = switch (riskLevel) {
                case "HIGH" -> List.of("High volatility detected", "Technical indicators show uncertainty");
                case "LOW" -> List.of("Stable trend indicators", "Low volatility environment");
                default -> List.of("Mixed technical signals", "Standard market conditions");
            };
            return objectMapper.writeValueAsString(reasons);
        } catch (Exception e) {
            return "[]";
        }
    }
    
    // Helper classes
    private record Scenario(String title, String text, String probability) {}
    
    @lombok.Data
    @lombok.Builder
    public static class AIInsightDto {
        private String summary;
        private String detailedAnalysis;
        private String scenariosJson;
        private String indicatorsJson;
        private String riskLevel;
        private String riskReasonsJson;
        private Double confidenceScore;
    }
}