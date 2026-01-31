package com.starenterprisesolutions.fintechplatform.wallet.api;

import com.starenterprisesolutions.fintechplatform.wallet.commands.CreateWalletCommand;
import com.starenterprisesolutions.fintechplatform.wallet.commands.CreateWalletCommandHandler;
import com.starenterprisesolutions.fintechplatform.wallet.commands.TransferUSDCCommand;
import com.starenterprisesolutions.fintechplatform.wallet.commands.TransferUSDCCommandHandler;
import com.starenterprisesolutions.fintechplatform.wallet.dtos.TransferRequestDto;
import com.starenterprisesolutions.fintechplatform.wallet.dtos.TransferResponseDto;
import com.starenterprisesolutions.fintechplatform.wallet.dtos.WalletResponseDto;
import com.starenterprisesolutions.fintechplatform.wallet.integration.dtos.TatumPortfolioResponse;
import com.starenterprisesolutions.fintechplatform.wallet.integration.dtos.TatumTransactionHistoryResponse;
import com.starenterprisesolutions.fintechplatform.wallet.queries.GetWalletBalanceQuery;
import com.starenterprisesolutions.fintechplatform.wallet.queries.GetWalletBalanceQueryHandler;
import com.starenterprisesolutions.fintechplatform.wallet.services.WalletService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/wallet")
@RequiredArgsConstructor
@Tag(name = "Wallet", description = "USDC Wallet Management")
@SecurityRequirement(name = "bearerAuth")
public class WalletController {

    private final CreateWalletCommandHandler createWalletCommandHandler;
    private final TransferUSDCCommandHandler transferUSDCCommandHandler;
    private final GetWalletBalanceQueryHandler getWalletBalanceQueryHandler;
    private final WalletService walletService;

    @PostMapping
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Create a new wallet", description = "Creates a new USDC wallet for the authenticated user. No request body required - the user ID is extracted from the JWT token.", responses = {
            @ApiResponse(responseCode = "200", description = "Wallet created successfully", content = @Content(schema = @Schema(implementation = WalletResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "User already has a wallet")
    })
    public ResponseEntity<WalletResponseDto> createWallet(@AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getSubject();

        CreateWalletCommand command = CreateWalletCommand.builder()
                .userId(userId)
                .build();

        String walletId = createWalletCommandHandler.handle(command);

        // Get the wallet details to return
        GetWalletBalanceQuery query = GetWalletBalanceQuery.builder()
                .userId(userId)
                .walletId(walletId)
                .build();

        WalletResponseDto response = getWalletBalanceQueryHandler.handle(query);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get wallet details", description = "Get details of the user's wallet")
    public ResponseEntity<WalletResponseDto> getWallet(@AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getSubject();

        // Find user's wallet
        GetWalletBalanceQuery query = GetWalletBalanceQuery.builder()
                .userId(userId)
                .walletId(null) // Will find by userId
                .build();

        WalletResponseDto response = getWalletBalanceQueryHandler.handle(query);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/balance")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get wallet balance")
    public ResponseEntity<WalletResponseDto> getBalance(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam String walletId) {

        String userId = jwt.getSubject();

        GetWalletBalanceQuery query = GetWalletBalanceQuery.builder()
                .userId(userId)
                .walletId(walletId)
                .build();

        WalletResponseDto response = getWalletBalanceQueryHandler.handle(query);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/transfer")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Transfer USDC to external address")
    public ResponseEntity<TransferResponseDto> transfer(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody TransferRequestDto request) {

        String userId = jwt.getSubject();

        TransferUSDCCommand command = TransferUSDCCommand.builder()
                .userId(userId)
                .walletId(request.getWalletId())
                .amount(request.getAmount())
                .toAddress(request.getToAddress())
                .memo(request.getMemo())
                .build();

        String transactionId = transferUSDCCommandHandler.handle(command);

        return ResponseEntity.ok(TransferResponseDto.builder()
                .transactionId(transactionId)
                .status("PROCESSING")
                .build());
    }

    @GetMapping("/portfolio")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get wallet portfolio from Tatum", description = "Get the complete portfolio (tokens and balances) for the wallet address from Tatum API v4")
    public ResponseEntity<TatumPortfolioResponse> getPortfolio(@AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getSubject();

        // Get user's wallet
        GetWalletBalanceQuery query = GetWalletBalanceQuery.builder()
                .userId(userId)
                .walletId(null)
                .build();

        WalletResponseDto wallet = getWalletBalanceQueryHandler.handle(query);

        // Get portfolio from Tatum
        TatumPortfolioResponse portfolio = walletService.getWalletPortfolio(wallet.getAddress());
        return ResponseEntity.ok(portfolio);
    }

    @GetMapping("/transactions")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get transaction history from Tatum", description = "Get the transaction history for the wallet address from Tatum API v4")
    public ResponseEntity<TatumTransactionHistoryResponse> getTransactions(@AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getSubject();

        // Get user's wallet
        GetWalletBalanceQuery query = GetWalletBalanceQuery.builder()
                .userId(userId)
                .walletId(null)
                .build();

        WalletResponseDto wallet = getWalletBalanceQueryHandler.handle(query);

        // Get transaction history from Tatum
        TatumTransactionHistoryResponse history = walletService.getWalletTransactionHistory(wallet.getAddress());
        return ResponseEntity.ok(history);
    }

    @PostMapping("/webhook/subscribe")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Subscribe to webhook notifications", description = "Subscribe to Tatum webhook notifications for the wallet address")
    public ResponseEntity<String> subscribeWebhook(@AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getSubject();

        // Get user's wallet
        GetWalletBalanceQuery query = GetWalletBalanceQuery.builder()
                .userId(userId)
                .walletId(null)
                .build();

        WalletResponseDto wallet = getWalletBalanceQueryHandler.handle(query);

        // Subscribe to webhook
        String subscriptionId = walletService.subscribeToWalletWebhook(wallet.getAddress(), userId);
        return ResponseEntity.ok(subscriptionId);
    }
}