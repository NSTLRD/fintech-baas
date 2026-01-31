package com.starenterprisesolutions.fintechplatform.remittance.dtos;

import com.starenterprisesolutions.fintechplatform.remittance.domain.RemittanceStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RemittanceResponseDto {
    
    private String id;
    private String beneficiaryId;
    private BigDecimal sourceAmount;
    private String sourceCurrency;
    private BigDecimal destinationAmount;
    private String destinationCurrency;
    private BigDecimal exchangeRate;
    private BigDecimal fee;
    private RemittanceStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;
}