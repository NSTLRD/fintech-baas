package com.starenterprisesolutions.fintechplatform.wallet.services;

import com.starenterprisesolutions.fintechplatform.wallet.commands.CreateWalletCommand;
import com.starenterprisesolutions.fintechplatform.wallet.commands.CreateWalletCommandHandler;
import com.starenterprisesolutions.fintechplatform.wallet.commands.TransferUSDCCommand;
import com.starenterprisesolutions.fintechplatform.wallet.commands.TransferUSDCCommandHandler;
import com.starenterprisesolutions.fintechplatform.wallet.domain.Wallet;
import com.starenterprisesolutions.fintechplatform.wallet.domain.WalletRepository;
import com.starenterprisesolutions.fintechplatform.wallet.dtos.TransactionHistoryResponseDto;
import com.starenterprisesolutions.fintechplatform.wallet.dtos.WalletResponseDto;
import com.starenterprisesolutions.fintechplatform.wallet.integration.TatumClient;
import com.starenterprisesolutions.fintechplatform.wallet.integration.dtos.*;
import com.starenterprisesolutions.fintechplatform.wallet.queries.GetTransactionHistoryQuery;
import com.starenterprisesolutions.fintechplatform.wallet.queries.GetTransactionHistoryQueryHandler;
import com.starenterprisesolutions.fintechplatform.wallet.queries.GetWalletBalanceQuery;
import com.starenterprisesolutions.fintechplatform.wallet.queries.GetWalletBalanceQueryHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class WalletService {

    private final WalletRepository walletRepository;
    private final CreateWalletCommandHandler createWalletCommandHandler;
    private final TransferUSDCCommandHandler transferUSDCCommandHandler;
    private final GetWalletBalanceQueryHandler getWalletBalanceQueryHandler;
    private final GetTransactionHistoryQueryHandler getTransactionHistoryQueryHandler;
    private final TatumClient tatumClient;

    public String createWallet(CreateWalletCommand command) {
        return createWalletCommandHandler.handle(command);
    }

    public String transferUSDC(TransferUSDCCommand command) {
        return transferUSDCCommandHandler.handle(command);
    }

    public WalletResponseDto getWalletBalance(String userId, String walletId) {
        GetWalletBalanceQuery query = GetWalletBalanceQuery.builder()
                .userId(userId)
                .walletId(walletId)
                .build();
        return getWalletBalanceQueryHandler.handle(query);
    }

    public TransactionHistoryResponseDto getTransactionHistory(String userId, String walletId, int page, int size) {
        GetTransactionHistoryQuery query = GetTransactionHistoryQuery.builder()
                .userId(userId)
                .walletId(walletId)
                .page(page)
                .size(size)
                .build();
        return getTransactionHistoryQueryHandler.handle(query);
    }

    public Optional<Wallet> findActiveWalletByUserId(String userId) {
        return walletRepository.findActiveWalletByUserId(UUID.fromString(userId));
    }

    @Transactional
    public TatumHDWalletResponse createHDWallet(String userId) {
        log.info("Creating HD wallet for user: {}", userId);
        return tatumClient.createHDWallet();
    }

    public TatumPortfolioResponse getWalletPortfolio(String address) {
        log.debug("Fetching portfolio for address: {}", address);
        return tatumClient.getWalletPortfolio(address);
    }

    public TatumTransactionHistoryResponse getWalletTransactionHistory(String address) {
        log.debug("Fetching transaction history for address: {}", address);
        return tatumClient.getTransactionHistory(address);
    }

    @Transactional
    public String sendERC20Transfer(String userId, String fromAddress, String toAddress, BigDecimal amount,
            String currency, String privateKey) {
        log.info("Sending ERC-20 transfer for user: {} from {} to {} amount: {} {}", userId, fromAddress, toAddress,
                amount, currency);

        TatumERC20TransferRequest request = TatumERC20TransferRequest.builder()
                .currency(currency)
                .to(toAddress)
                .amount(amount)
                .fromPrivateKey(privateKey)
                .build();

        return tatumClient.sendERC20Transfer(request);
    }

    public String subscribeToWalletWebhook(String address, String userId) {
        log.info("Subscribing to webhook for address: {} user: {}", address, userId);

        TatumWebhookSubscriptionRequest request = TatumWebhookSubscriptionRequest.builder()
                .type("ADDRESS_TRANSACTION")
                .attr(TatumWebhookSubscriptionRequest.TatumWebhookAttributes.builder()
                        .address(address)
                        .chain("ETH")
                        .url("https://your-domain.com/api/v1/wallet/webhooks/tatum")
                        .build())
                .build();

        return tatumClient.subscribeToWebhook(request);
    }

    @Transactional
    public void processWebhookNotification(TatumWebhookPayload payload) {
        log.info("Processing Tatum webhook notification for transaction: {}", payload.getData().getHash());

        TatumWebhookPayload.TatumWebhookData data = payload.getData();

        Optional<Wallet> walletOpt = walletRepository.findByAddress(data.getTo());

        if (walletOpt.isPresent()) {
            Wallet wallet = walletOpt.get();

            if ("COMPLETED".equals(data.getStatus())) {
                TatumPortfolioResponse portfolio = getWalletPortfolio(wallet.getAddress());
                updateWalletBalanceFromPortfolio(wallet, portfolio);
            }

            log.info("Updated wallet balance for transaction: {}", data.getHash());
        } else {
            log.warn("Wallet not found for address: {}", data.getTo());
        }
    }

    private void updateWalletBalanceFromPortfolio(Wallet wallet, TatumPortfolioResponse portfolio) {
        if (portfolio.getAssets() != null && !portfolio.getAssets().isEmpty()) {
            BigDecimal usdcBalance = portfolio.getAssets().stream()
                    .filter(asset -> "USDC".equals(asset.getSymbol()))
                    .map(TatumPortfolioResponse.TatumAsset::getBalance)
                    .findFirst()
                    .orElse(BigDecimal.ZERO);

            wallet.setBalance(usdcBalance);
            walletRepository.save(wallet);
        }
    }
}