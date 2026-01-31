package com.starenterprisesolutions.fintechplatform.advisor.dtos;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class PortfolioInsightRequestDto {
    
    @NotNull(message = "User ID is required")
    private UUID userId;
    
    @NotBlank(message = "Broker account ID is required")
    private String brokerAccountId;
    
    private ConstraintsDto constraints;
    
    @Data
    public static class ConstraintsDto {
        @DecimalMin(value = "0.01", message = "Max single asset percentage must be at least 1%")
        @DecimalMax(value = "1.00", message = "Max single asset percentage cannot exceed 100%")
        private Double maxSingleAssetPct = 0.20; // 20% default
        
        private List<String> avoidSectors;
        private List<String> preferredAssets;
        private Double minCashPosition = 0.05; // 5% default
        private String rebalanceFrequency = "MONTHLY";
    }
}