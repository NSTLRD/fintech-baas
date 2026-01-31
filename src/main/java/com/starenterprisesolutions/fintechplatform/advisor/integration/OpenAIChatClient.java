package com.starenterprisesolutions.fintechplatform.advisor.integration;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
// Removed Spring AI ChatClient import - using custom implementation
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class OpenAIChatClient {
    
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    
    @Value("${spring.ai.openai.api-key}")
    private String apiKey;
    
    @Value("${spring.ai.openai.chat.options.model:gpt-4o}")
    private String model;
    
    @Value("${spring.ai.openai.chat.options.temperature:0.7}")
    private Double temperature;
    
    @Value("${spring.ai.openai.chat.options.max-tokens:2000}")
    private Integer maxTokens;
    
    private static final String OPENAI_API_URL = "https://api.openai.com/v1/chat/completions";
    
    public String call(String message) {
        return callWithSystemMessage(message, null);
    }
    
    public String callWithSystemMessage(String userMessage, String systemMessage) {
        // Validate API key
        if (apiKey == null || apiKey.trim().isEmpty() || "your-openai-api-key".equals(apiKey)) {
            log.error("OpenAI API key is not properly configured");
            return "AI service is not properly configured. Please contact your administrator.";
        }
        
        try {
            OpenAIRequest request = createRequest(userMessage, systemMessage);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);
            
            HttpEntity<OpenAIRequest> entity = new HttpEntity<>(request, headers);
            
            log.debug("Calling OpenAI API with model: {} for message length: {}", model, userMessage.length());
            
            try {
                ResponseEntity<OpenAIResponse> responseEntity = restTemplate.exchange(
                    OPENAI_API_URL,
                    HttpMethod.POST,
                    entity,
                    OpenAIResponse.class
                );
                
                OpenAIResponse response = responseEntity.getBody();
                
                if (response != null && !response.getChoices().isEmpty()) {
                    String aiResponse = response.getChoices().get(0).getMessage().getContent();
                    log.debug("Received AI response with length: {}", aiResponse.length());
                    return aiResponse;
                } else {
                    log.warn("Empty response from OpenAI API");
                    return "I apologize, but I'm unable to provide a response at the moment. This is educational content only and not financial advice.";
                }
                
            } catch (RestClientException e) {
                log.error("HTTP error calling OpenAI API: {}", e.getMessage());
                
                if (e.getMessage().contains("401")) {
                    return "API authentication failed. Please check your OpenAI API key configuration.";
                } else if (e.getMessage().contains("429")) {
                    return "Rate limit exceeded. Please try again in a moment.";
                } else if (e.getMessage().contains("503") || e.getMessage().contains("502")) {
                    return "OpenAI service temporarily unavailable. Please try again later.";
                }
                
                return "I'm experiencing technical difficulties. Please try again later. Remember, this is educational content only and not financial advice.";
            }
            
        } catch (Exception e) {
            log.error("Unexpected error calling OpenAI API", e);
            return "I'm experiencing technical difficulties. Please try again later. Remember, this is educational content only and not financial advice.";
        }
    }
    
    public String callWithMessages(List<ChatMessage> messages) {
        try {
            OpenAIRequest request = OpenAIRequest.builder()
                .model(model)
                .messages(messages)
                .temperature(temperature)
                .maxTokens(maxTokens)
                .build();
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);
            
            HttpEntity<OpenAIRequest> entity = new HttpEntity<>(request, headers);
            
            OpenAIResponse response = restTemplate.exchange(
                OPENAI_API_URL,
                HttpMethod.POST,
                entity,
                OpenAIResponse.class
            ).getBody();
            
            if (response != null && !response.getChoices().isEmpty()) {
                return response.getChoices().get(0).getMessage().getContent();
            }
            
            return "Unable to generate response";
            
        } catch (Exception e) {
            log.error("Error calling OpenAI API with messages", e);
            return "Technical error occurred";
        }
    }
    
    private OpenAIRequest createRequest(String userMessage, String systemMessage) {
        OpenAIRequest.OpenAIRequestBuilder builder = OpenAIRequest.builder()
            .model(model)
            .temperature(temperature)
            .maxTokens(maxTokens);
        
        if (systemMessage != null && !systemMessage.trim().isEmpty()) {
            builder.messages(List.of(
                ChatMessage.system(systemMessage),
                ChatMessage.user(userMessage)
            ));
        } else {
            builder.messages(List.of(ChatMessage.user(userMessage)));
        }
        
        return builder.build();
    }
    
    // DTOs for OpenAI API
    @Data
    @lombok.Builder
    public static class OpenAIRequest {
        private String model;
        private List<ChatMessage> messages;
        private Double temperature;
        @JsonProperty("max_tokens")
        private Integer maxTokens;
    }
    
    @Data
    public static class OpenAIResponse {
        private String id;
        private String object;
        private Long created;
        private String model;
        private List<Choice> choices;
        private Usage usage;
        
        @Data
        public static class Choice {
            private Integer index;
            private ChatMessage message;
            @JsonProperty("finish_reason")
            private String finishReason;
        }
        
        @Data
        public static class Usage {
            @JsonProperty("prompt_tokens")
            private Integer promptTokens;
            @JsonProperty("completion_tokens")
            private Integer completionTokens;
            @JsonProperty("total_tokens")
            private Integer totalTokens;
        }
    }
    
    @Data
    @lombok.Builder
    public static class ChatMessage {
        private String role;
        private String content;
        
        public static ChatMessage system(String content) {
            return ChatMessage.builder().role("system").content(content).build();
        }
        
        public static ChatMessage user(String content) {
            return ChatMessage.builder().role("user").content(content).build();
        }
        
        public static ChatMessage assistant(String content) {
            return ChatMessage.builder().role("assistant").content(content).build();
        }
    }
}