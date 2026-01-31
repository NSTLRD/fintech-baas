package com.starenterprisesolutions.fintechplatform.investment.services;

import com.starenterprisesolutions.fintechplatform.investment.commands.CreateInvestmentAccountCommand;
import com.starenterprisesolutions.fintechplatform.investment.commands.CreateInvestmentAccountCommandHandler;
import com.starenterprisesolutions.fintechplatform.investment.commands.PlaceOrderCommand;
import com.starenterprisesolutions.fintechplatform.investment.commands.PlaceOrderCommandHandler;
import com.starenterprisesolutions.fintechplatform.investment.domain.InvestmentAccount;
import com.starenterprisesolutions.fintechplatform.investment.domain.InvestmentAccountRepository;
import com.starenterprisesolutions.fintechplatform.investment.domain.AccountStatus;
import com.starenterprisesolutions.fintechplatform.investment.dtos.InvestmentAccountResponseDto;
import com.starenterprisesolutions.fintechplatform.investment.dtos.OrderResponseDto;
import com.starenterprisesolutions.fintechplatform.investment.integration.AlpacaClient;
import com.starenterprisesolutions.fintechplatform.investment.integration.dtos.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class InvestmentService {
    
    private final InvestmentAccountRepository investmentAccountRepository;
    private final AlpacaClient alpacaClient;
    private final CreateInvestmentAccountCommandHandler createInvestmentAccountCommandHandler;
    private final PlaceOrderCommandHandler placeOrderCommandHandler;
    
    public String createInvestmentAccount(CreateInvestmentAccountCommand command) {
        log.info("Creating investment account for user: {}", command.getUserId());
        
        return createInvestmentAccountCommandHandler.handle(command);
    }
    
    public String placeOrder(PlaceOrderCommand command) {
        log.info("Placing order for user: {} - {} {} {}", 
            command.getUserId(), command.getSide(), command.getQuantity(), command.getSymbol());
        
        return placeOrderCommandHandler.handle(command);
    }
    
    public Optional<InvestmentAccount> findByUserId(UUID userId) {
        return investmentAccountRepository.findByUserId(userId);
    }
    
    public InvestmentAccountResponseDto getAccountDetails(UUID userId) {
        InvestmentAccount account = investmentAccountRepository.findByUserId(userId)
            .orElseThrow(() -> new IllegalStateException("Investment account not found"));
        
        return InvestmentAccountResponseDto.builder()
            .id(account.getId())
            .userId(account.getUserId())
            .alpacaAccountId(account.getAlpacaAccountId())
            .status(account.getStatus())
            .approvedAt(account.getApprovedAt())
            .createdAt(account.getCreatedAt())
            .build();
    }
    
    public List<AlpacaOrdersResponse> getOrders(UUID userId, String status, Integer limit) {
        log.debug("Fetching orders for user: {}", userId);
        
        InvestmentAccount account = investmentAccountRepository.findByUserId(userId)
            .orElseThrow(() -> new IllegalStateException("Investment account not found"));
            
        AlpacaOrdersResponse[] orders = alpacaClient.getOrders(account.getAlpacaAccountId(), status, limit);
        return Arrays.asList(orders);
    }
    
    public List<AlpacaPositionResponse> getPositions(UUID userId) {
        log.debug("Fetching positions for user: {}", userId);
        
        InvestmentAccount account = investmentAccountRepository.findByUserId(userId)
            .orElseThrow(() -> new IllegalStateException("Investment account not found"));
            
        AlpacaPositionResponse[] positions = alpacaClient.getPositions(account.getAlpacaAccountId());
        return Arrays.asList(positions);
    }
    
    public List<AlpacaAssetResponse> getAssets(String status, String assetClass) {
        log.debug("Fetching assets with status: {} and class: {}", status, assetClass);
        
        AlpacaAssetResponse[] assets = alpacaClient.getAssets(status, assetClass);
        return Arrays.asList(assets);
    }
    
    public AlpacaAssetResponse getAsset(String symbol) {
        log.debug("Fetching asset: {}", symbol);
        return alpacaClient.getAsset(symbol);
    }
    
    public AlpacaClockResponse getMarketClock() {
        log.debug("Fetching market clock");
        return alpacaClient.getClock();
    }
    
    public List<AlpacaCalendarResponse> getMarketCalendar(String start, String end) {
        log.debug("Fetching market calendar from {} to {}", start, end);
        
        AlpacaCalendarResponse[] calendar = alpacaClient.getCalendar(start, end);
        return Arrays.asList(calendar);
    }
    
    public void cancelOrder(UUID userId, String orderId) {
        log.info("Cancelling order {} for user {}", orderId, userId);
        
        InvestmentAccount account = investmentAccountRepository.findByUserId(userId)
            .orElseThrow(() -> new IllegalStateException("Investment account not found"));
            
        alpacaClient.cancelOrder(account.getAlpacaAccountId(), orderId);
    }
}