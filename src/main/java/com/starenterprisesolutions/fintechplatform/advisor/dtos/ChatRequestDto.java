package com.starenterprisesolutions.fintechplatform.advisor.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.UUID;

@Data
public class ChatRequestDto {
    
    private UUID sessionId; // Optional, create new if null
    
    @NotNull(message = "User ID is required")
    private UUID userId;
    
    @NotBlank(message = "Message is required")
    @Size(max = 2000, message = "Message cannot exceed 2000 characters")
    private String message;
    
    private ChatContextDto context;
    
    @Data
    public static class ChatContextDto {
        private String riskProfile;
        private String horizon;
        private String currentSymbol; // Context if user is viewing a specific stock
        private String portfolioValue;
        private Boolean includePortfolioData = false;
    }
}