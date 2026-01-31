package com.starenterprisesolutions.fintechplatform.advisor.commands;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class CreateChatSessionCommand {
    
    private UUID userId;
    private UUID sessionId; // Optional, create new if null
    private String message;
    private ChatContext context;
    private String correlationId;
    
    @Data
    @Builder
    public static class ChatContext {
        private String riskProfile;
        private String horizon;
        private String currentSymbol;
        private String portfolioValue;
        private Boolean includePortfolioData;
    }
}