package com.starenterprisesolutions.fintechplatform.investment.api;

import com.starenterprisesolutions.fintechplatform.investment.commands.CreateInvestmentAccountCommand;
import com.starenterprisesolutions.fintechplatform.investment.commands.CreateInvestmentAccountCommandHandler;
import com.starenterprisesolutions.fintechplatform.investment.commands.PlaceOrderCommand;
import com.starenterprisesolutions.fintechplatform.investment.commands.PlaceOrderCommandHandler;
import com.starenterprisesolutions.fintechplatform.investment.dtos.CreateInvestmentAccountRequestDto;
import com.starenterprisesolutions.fintechplatform.investment.dtos.PlaceOrderRequestDto;
import com.starenterprisesolutions.fintechplatform.investment.integration.dtos.*;
import com.starenterprisesolutions.fintechplatform.investment.queries.*;
import com.starenterprisesolutions.fintechplatform.investment.services.InvestmentService;
import com.starenterprisesolutions.fintechplatform.investment.integration.AlpacaClient;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/investment")
@RequiredArgsConstructor
@Tag(name = "Investment", description = "Investment Account & Trading")
@SecurityRequirement(name = "bearerAuth")
public class InvestmentController {
    
    private final CreateInvestmentAccountCommandHandler createInvestmentAccountCommandHandler;
    private final PlaceOrderCommandHandler placeOrderCommandHandler;
    private final GetInvestmentAccountQueryHandler getInvestmentAccountQueryHandler;
    private final GetOrdersQueryHandler getOrdersQueryHandler;
    private final GetPositionsQueryHandler getPositionsQueryHandler;
    private final InvestmentService investmentService;
    private final AlpacaClient alpacaClient;

    @PostMapping("/accounts")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Create investment account (KYC required)")
    public ResponseEntity<String> createAccount(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CreateInvestmentAccountRequestDto request) {
        
        CreateInvestmentAccountCommand command = CreateInvestmentAccountCommand.builder()
            .userId(UUID.fromString(jwt.getSubject()))
            .firstName(request.getFirstName())
            .lastName(request.getLastName())
            .email(request.getEmail())
            .phoneNumber(request.getPhoneNumber())
            .streetAddress(request.getStreetAddress())
            .city(request.getCity())
            .state(request.getState())
            .postalCode(request.getPostalCode())
            .dateOfBirth(request.getDateOfBirth())
            .taxId(request.getTaxId())
            .build();
        
        String accountId = createInvestmentAccountCommandHandler.handle(command);
        return ResponseEntity.ok(accountId);
    }
    
    @GetMapping("/accounts")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get investment account details")
    public ResponseEntity<AlpacaAccountResponse> getAccount(@AuthenticationPrincipal Jwt jwt) {
        GetInvestmentAccountQuery query = GetInvestmentAccountQuery.builder()
            .userId(UUID.fromString(jwt.getSubject()))
            .build();
            
        Optional<AlpacaAccountResponse> account = getInvestmentAccountQueryHandler.handle(query);
        return account.map(ResponseEntity::ok)
                     .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/accounts/{accountId}")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get specific investment account details")
    public ResponseEntity<AlpacaAccountResponse> getAccountById(
            @PathVariable String accountId,
            @AuthenticationPrincipal Jwt jwt) {
        GetInvestmentAccountQuery query = GetInvestmentAccountQuery.builder()
            .userId(UUID.fromString(jwt.getSubject()))
            .accountId(UUID.fromString(accountId))
            .build();
            
        Optional<AlpacaAccountResponse> account = getInvestmentAccountQueryHandler.handle(query);
        return account.map(ResponseEntity::ok)
                     .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping("/orders")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Place a trade order")
    public ResponseEntity<String> placeOrder(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody PlaceOrderRequestDto request) {
        
        PlaceOrderCommand command = PlaceOrderCommand.builder()
            .userId(UUID.fromString(jwt.getSubject()))
            .symbol(request.getSymbol())
            .side(String.valueOf(request.getSide()))
            .orderType(request.getOrderType())
            .timeInForce(request.getTimeInForce())
            .quantity(request.getQuantity())
            .limitPrice(request.getLimitPrice())
            .build();
        
        String orderId = placeOrderCommandHandler.handle(command);
        return ResponseEntity.ok(orderId);
    }
    
    @GetMapping("/orders")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get trade orders")
    public ResponseEntity<List<AlpacaOrdersResponse>> getOrders(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "50") Integer limit) {
        
        GetOrdersQuery query = GetOrdersQuery.builder()
            .userId(UUID.fromString(jwt.getSubject()))
            .status(status)
            .limit(limit)
            .build();
            
        List<AlpacaOrdersResponse> orders = getOrdersQueryHandler.handle(query);
        return ResponseEntity.ok(orders);
    }
    
    @DeleteMapping("/orders/{orderId}")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Cancel a trade order")
    public ResponseEntity<Void> cancelOrder(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable String orderId) {
        
        investmentService.cancelOrder(UUID.fromString(jwt.getSubject()), orderId);
        return ResponseEntity.ok().build();
    }
    
    @GetMapping("/positions")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get investment positions")
    public ResponseEntity<List<AlpacaPositionResponse>> getPositions(@AuthenticationPrincipal Jwt jwt) {
        GetPositionsQuery query = GetPositionsQuery.builder()
            .userId(UUID.fromString(jwt.getSubject()))
            .build();
            
        List<AlpacaPositionResponse> positions = getPositionsQueryHandler.handle(query);
        return ResponseEntity.ok(positions);
    }
    
    @GetMapping("/assets")
    @Operation(summary = "Get available assets for trading")
    public ResponseEntity<List<AlpacaAssetResponse>> getAssets(
            @RequestParam(defaultValue = "all") String status,
            @RequestParam(defaultValue = "us_equity") String assetClass) {
        
        AlpacaAssetResponse[] assets = alpacaClient.getAssets(status, assetClass);
        return ResponseEntity.ok(Arrays.asList(assets));
    }
    
    @GetMapping("/assets/{symbol}")
    @Operation(summary = "Get specific asset details")
    public ResponseEntity<AlpacaAssetResponse> getAsset(@PathVariable String symbol) {
        AlpacaAssetResponse asset = alpacaClient.getAsset(symbol);
        return ResponseEntity.ok(asset);
    }
    
    @GetMapping("/clock")
    @Operation(summary = "Get market clock status")
    public ResponseEntity<AlpacaClockResponse> getMarketClock() {
        AlpacaClockResponse clock = alpacaClient.getClock();
        return ResponseEntity.ok(clock);
    }
    
    @GetMapping("/calendar")
    @Operation(summary = "Get market calendar")
    public ResponseEntity<List<AlpacaCalendarResponse>> getMarketCalendar(
            @RequestParam String start,
            @RequestParam String end) {
        
        AlpacaCalendarResponse[] calendar = alpacaClient.getCalendar(start, end);
        return ResponseEntity.ok(Arrays.asList(calendar));
    }
}
