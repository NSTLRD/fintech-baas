package com.starenterprisesolutions.fintechplatform.advisor.dtos;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
public class ChatResponseDto {
    
    private UUID sessionId;
    private String reply;
    private List<String> followUps;
    private List<SuggestedActionDto> suggestedActions;
    private String disclaimer;
    private LocalDateTime timestamp;
    private Integer tokensUsed;
    private Double confidence;
    
    @Data
    @Builder
    public static class SuggestedActionDto {
        private String type; // ANALYZE_SYMBOL, VIEW_PORTFOLIO, CREATE_ALERT
        private String label;
        private String description;
        private Object payload; // Additional data for the action
    }
}