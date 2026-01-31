package com.starenterprisesolutions.fintechplatform.wallet.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransferResponseDto {
    
    private String transactionId;
    private String status;
    private String txHash;
}