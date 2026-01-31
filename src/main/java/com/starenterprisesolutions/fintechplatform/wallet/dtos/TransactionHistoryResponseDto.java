package com.starenterprisesolutions.fintechplatform.wallet.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransactionHistoryResponseDto {
    
    private List<TransactionResponseDto> transactions;
    private int totalPages;
    private long totalElements;
    private int currentPage;
    private int size;
}