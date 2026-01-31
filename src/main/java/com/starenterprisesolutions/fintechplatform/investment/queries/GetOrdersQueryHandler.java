package com.starenterprisesolutions.fintechplatform.investment.queries;

import com.starenterprisesolutions.fintechplatform.investment.domain.InvestmentAccount;
import com.starenterprisesolutions.fintechplatform.investment.domain.InvestmentAccountRepository;
import com.starenterprisesolutions.fintechplatform.investment.integration.AlpacaClient;
import com.starenterprisesolutions.fintechplatform.investment.integration.dtos.AlpacaOrdersResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GetOrdersQueryHandler {
    private final InvestmentAccountRepository investmentAccountRepository;
    private final AlpacaClient alpacaClient;
    
    public List<AlpacaOrdersResponse> handle(GetOrdersQuery query) {
        InvestmentAccount account = investmentAccountRepository.findByUserId(query.getUserId())
            .orElseThrow(() -> new IllegalStateException("Investment account not found"));
            
        AlpacaOrdersResponse[] orders = alpacaClient.getOrders(
            account.getAlpacaAccountId(), 
            query.getStatus(), 
            query.getLimit()
        );
        
        return Arrays.asList(orders);
    }
}