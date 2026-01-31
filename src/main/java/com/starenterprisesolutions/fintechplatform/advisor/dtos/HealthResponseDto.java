package com.starenterprisesolutions.fintechplatform.advisor.dtos;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class HealthResponseDto {
    
    private String status; // UP, DOWN
    private String model;
    private String version;
    private LocalDateTime timestamp;
    private ServiceHealthDto aiService;
    private ServiceHealthDto marketDataService;
    private ServiceHealthDto database;
    
    @Data
    @Builder
    public static class ServiceHealthDto {
        private String status;
        private String message;
        private Long responseTime; // milliseconds
    }
}