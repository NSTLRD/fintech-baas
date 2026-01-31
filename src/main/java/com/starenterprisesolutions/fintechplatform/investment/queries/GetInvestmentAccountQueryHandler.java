package com.starenterprisesolutions.fintechplatform.investment.queries;

import com.starenterprisesolutions.fintechplatform.investment.domain.InvestmentAccount;
import com.starenterprisesolutions.fintechplatform.investment.domain.InvestmentAccountRepository;
import com.starenterprisesolutions.fintechplatform.investment.integration.AlpacaClient;
import com.starenterprisesolutions.fintechplatform.investment.integration.dtos.AlpacaAccountResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class GetInvestmentAccountQueryHandler {
    private final InvestmentAccountRepository investmentAccountRepository;
    private final AlpacaClient alpacaClient;
    
    public Optional<AlpacaAccountResponse> handle(GetInvestmentAccountQuery query) {
        Optional<InvestmentAccount> account;
        
        if (query.getAccountId() != null) {
            account = investmentAccountRepository.findById(query.getAccountId());
        } else {
            account = investmentAccountRepository.findByUserId(query.getUserId());
        }
        
        if (account.isPresent()) {
            AlpacaAccountResponse alpacaAccount = alpacaClient.getAccount(account.get().getAlpacaAccountId());
            return Optional.of(alpacaAccount);
        }
        
        return Optional.empty();
    }
}