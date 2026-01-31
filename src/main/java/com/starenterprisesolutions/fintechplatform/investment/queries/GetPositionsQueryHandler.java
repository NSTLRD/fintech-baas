package com.starenterprisesolutions.fintechplatform.investment.queries;

import com.starenterprisesolutions.fintechplatform.investment.domain.InvestmentAccount;
import com.starenterprisesolutions.fintechplatform.investment.domain.InvestmentAccountRepository;
import com.starenterprisesolutions.fintechplatform.investment.integration.AlpacaClient;
import com.starenterprisesolutions.fintechplatform.investment.integration.dtos.AlpacaPositionResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GetPositionsQueryHandler {
    private final InvestmentAccountRepository investmentAccountRepository;
    private final AlpacaClient alpacaClient;
    
    public List<AlpacaPositionResponse> handle(GetPositionsQuery query) {
        InvestmentAccount account = investmentAccountRepository.findByUserId(query.getUserId())
            .orElseThrow(() -> new IllegalStateException("Investment account not found"));
            
        AlpacaPositionResponse[] positions = alpacaClient.getPositions(account.getAlpacaAccountId());
        return Arrays.asList(positions);
    }
}