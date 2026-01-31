package com.starenterprisesolutions.fintechplatform.wallet.dtos;

import com.starenterprisesolutions.fintechplatform.wallet.domain.TransactionStatus;
import com.starenterprisesolutions.fintechplatform.wallet.domain.TransactionType;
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
public class TransactionResponseDto {
    
    private String id;
    private TransactionType type;
    private BigDecimal amount;
    private BigDecimal fee;
    private String currency;
    private TransactionStatus status;
    private String txHash;
    private String toAddress;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;
}