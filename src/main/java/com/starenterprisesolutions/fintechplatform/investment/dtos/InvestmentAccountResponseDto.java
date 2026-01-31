package com.starenterprisesolutions.fintechplatform.investment.dtos;

import com.starenterprisesolutions.fintechplatform.investment.domain.AccountStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InvestmentAccountResponseDto {
    
    private UUID id;
    private UUID userId;
    private String alpacaAccountId;
    private AccountStatus status;
    private LocalDateTime approvedAt;
    private LocalDateTime createdAt;
}