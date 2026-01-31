package com.starenterprisesolutions.fintechplatform.investment.commands;

import com.starenterprisesolutions.fintechplatform.investment.domain.InvestmentAccount;
import com.starenterprisesolutions.fintechplatform.investment.domain.InvestmentAccountRepository;
import com.starenterprisesolutions.fintechplatform.investment.integration.AlpacaClient;
import com.starenterprisesolutions.fintechplatform.investment.integration.dtos.AlpacaOrderRequest;
import com.starenterprisesolutions.fintechplatform.investment.integration.dtos.AlpacaOrderResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j
public class PlaceOrderCommandHandler {
    
    private final InvestmentAccountRepository investmentAccountRepository;
    private final AlpacaClient alpacaClient;
    
    @Transactional
    public String handle(PlaceOrderCommand command) {
        log.info("Placing order for user: {} - {} {} {}", 
            command.getUserId(), command.getSide(), command.getQuantity(), command.getSymbol());
        
        InvestmentAccount account = investmentAccountRepository.findByUserId(command.getUserId())
            .orElseThrow(() -> new IllegalStateException("Investment account not found"));
            
        AlpacaOrderRequest orderRequest = AlpacaOrderRequest.builder()
            .symbol(command.getSymbol())
            .qty(command.getQuantity())
            .side(command.getSide())
            .type(command.getOrderType())
            .timeInForce(command.getTimeInForce())
            .limitPrice(command.getLimitPrice())
            .build();
            
        AlpacaOrderResponse orderResponse = alpacaClient.placeOrder(account.getAlpacaAccountId(), orderRequest);
        
        log.info("Order placed successfully with ID: {}", orderResponse.getId());
        return orderResponse.getId();
    }
}