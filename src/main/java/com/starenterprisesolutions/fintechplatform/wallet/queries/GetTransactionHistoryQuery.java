package com.starenterprisesolutions.fintechplatform.wallet.queries;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GetTransactionHistoryQuery {
    private String userId;
    private String walletId;
    private int page = 0;
    private int size = 20;
}