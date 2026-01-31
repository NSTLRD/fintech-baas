package com.starenterprisesolutions.fintechplatform.wallet.integration;

import com.starenterprisesolutions.fintechplatform.shared.exception.ExternalServiceException;
import com.starenterprisesolutions.fintechplatform.wallet.integration.dtos.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
@Slf4j
public class TatumClient {

    private final WebClient.Builder webClientBuilder;
    private final TatumConfig tatumConfig;

    public TatumHDWalletResponse createHDWallet() {
        log.info("Creating Tatum HD wallet");

        try {
            return webClientBuilder.build()
                    .post()
                    .uri(tatumConfig.getBaseUrl() + "/v3/ethereum/wallet")
                    .header("x-api-key", tatumConfig.getApiKey())
                    .bodyValue("{}")
                    .retrieve()
                    .bodyToMono(TatumHDWalletResponse.class)
                    .onErrorMap(ex -> new ExternalServiceException("Failed to create Tatum HD wallet", ex))
                    .block();
        } catch (Exception e) {
            log.error("Error creating Tatum HD wallet", e);
            throw new ExternalServiceException("Tatum service temporarily unavailable", e);
        }
    }

    public TatumWalletResponse createWallet(String currency) {
        log.info("Creating Tatum wallet for currency: {}", currency);

        try {
            // First, create an HD wallet to get the xpub
            TatumHDWalletResponse hdWallet = webClientBuilder.build()
                    .get()
                    .uri(tatumConfig.getBaseUrl() + "/v3/ethereum/wallet")
                    .header("x-api-key", tatumConfig.getApiKey())
                    .retrieve()
                    .bodyToMono(TatumHDWalletResponse.class)
                    .block();

            if (hdWallet == null || hdWallet.getXpub() == null) {
                throw new ExternalServiceException("Failed to generate HD wallet");
            }

            // Generate an address from the xpub
            TatumAddressResponse addressResponse = webClientBuilder.build()
                    .get()
                    .uri(tatumConfig.getBaseUrl() + "/v3/ethereum/address/" + hdWallet.getXpub() + "/0")
                    .header("x-api-key", tatumConfig.getApiKey())
                    .retrieve()
                    .bodyToMono(TatumAddressResponse.class)
                    .block();

            if (addressResponse == null || addressResponse.getAddress() == null) {
                throw new ExternalServiceException("Failed to generate wallet address");
            }

            // Return wallet response with generated data
            return TatumWalletResponse.builder()
                    .id(java.util.UUID.randomUUID().toString())
                    .currency(currency)
                    .balance(BigDecimal.ZERO)
                    .active(true)
                    .address(addressResponse.getAddress())
                    .build();

        } catch (Exception e) {
            log.error("Error creating Tatum wallet for currency: {}", currency, e);
            throw new ExternalServiceException("Failed to create wallet", e);
        }
    }

    public TatumPortfolioResponse getWalletPortfolio(String address) {
        log.debug("Fetching wallet portfolio for address: {}", address);

        try {
            return webClientBuilder.build()
                    .get()
                    .uri(uriBuilder -> uriBuilder
                            .scheme("https")
                            .host("api.tatum.io")
                            .path("/v4/data/wallet/portfolio")
                            .queryParam("chain", "ethereum-mainnet")
                            .queryParam("addresses", address)
                            .queryParam("tokenTypes", "fungible,native")
                            .build())
                    .header("x-api-key", tatumConfig.getApiKey())
                    .header("accept", "application/json")
                    .retrieve()
                    .bodyToMono(TatumPortfolioResponse.class)
                    .onErrorReturn(TatumPortfolioResponse.builder().build())
                    .block();
        } catch (Exception e) {
            log.error("Error fetching portfolio for address: {}", address, e);
            return TatumPortfolioResponse.builder().build();
        }
    }

    public TatumTransactionHistoryResponse getTransactionHistory(String address) {
        log.debug("Fetching transaction history for address: {}", address);

        try {
            return webClientBuilder.build()
                    .get()
                    .uri(uriBuilder -> uriBuilder
                            .scheme("https")
                            .host("api.tatum.io")
                            .path("/v4/data/transactions/history")
                            .queryParam("chain", "ethereum-mainnet")
                            .queryParam("addresses", address)
                            .queryParam("sort", "DESC")
                            .build())
                    .header("x-api-key", tatumConfig.getApiKey())
                    .header("accept", "application/json")
                    .retrieve()
                    .bodyToMono(TatumTransactionHistoryResponse.class)
                    .onErrorReturn(TatumTransactionHistoryResponse.builder().build())
                    .block();
        } catch (Exception e) {
            log.error("Error fetching transaction history for address: {}", address, e);
            return TatumTransactionHistoryResponse.builder().build();
        }
    }

    public String sendERC20Transfer(TatumERC20TransferRequest request) {
        log.info("Sending ERC-20 transfer: {} {} to {}", request.getAmount(), request.getCurrency(), request.getTo());

        try {
            TatumTransferResponse response = webClientBuilder.build()
                    .post()
                    .uri(tatumConfig.getBaseUrl() + "/v3/ethereum/transaction")
                    .header("x-api-key", tatumConfig.getApiKey())
                    .header("Content-Type", "application/json")
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(TatumTransferResponse.class)
                    .onErrorMap(ex -> new ExternalServiceException("Failed to process ERC-20 transfer", ex))
                    .block();

            return response != null ? response.getTxId() : null;
        } catch (Exception e) {
            log.error("Error processing ERC-20 transfer", e);
            throw new ExternalServiceException("Failed to process transfer", e);
        }
    }

    public String transferUSDC(String fromAccountId, String toAddress, BigDecimal amount) {
        log.info("Transferring USDC: {} from account {} to {}", amount, fromAccountId, toAddress);

        try {
            TatumTransferRequest request = TatumTransferRequest.builder()
                    .senderAccountId(fromAccountId)
                    .address(toAddress)
                    .amount(amount.toString())
                    .build();

            TatumTransferResponse response = webClientBuilder.build()
                    .post()
                    .uri(tatumConfig.getBaseUrl() + "/v3/ledger/transaction")
                    .header("x-api-key", tatumConfig.getApiKey())
                    .header("Content-Type", "application/json")
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(TatumTransferResponse.class)
                    .onErrorMap(ex -> new ExternalServiceException("Failed to transfer USDC", ex))
                    .block();

            return response != null ? response.getTxId() : null;
        } catch (Exception e) {
            log.error("Error transferring USDC", e);
            throw new ExternalServiceException("Failed to transfer USDC", e);
        }
    }

    public String subscribeToWebhook(TatumWebhookSubscriptionRequest request) {
        log.info("Subscribing to webhook for address: {}", request.getAttr().getAddress());

        try {
            return webClientBuilder.build()
                    .post()
                    .uri(uriBuilder -> uriBuilder
                            .scheme("https")
                            .host("api.tatum.io")
                            .path("/v4/subscription")
                            .queryParam("type", "mainnet")
                            .build())
                    .header("x-api-key", tatumConfig.getApiKey())
                    .header("Content-Type", "application/json")
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(String.class)
                    .onErrorMap(ex -> new ExternalServiceException("Failed to subscribe to webhook", ex))
                    .block();
        } catch (Exception e) {
            log.error("Error subscribing to webhook", e);
            throw new ExternalServiceException("Failed to subscribe to webhook", e);
        }
    }
}