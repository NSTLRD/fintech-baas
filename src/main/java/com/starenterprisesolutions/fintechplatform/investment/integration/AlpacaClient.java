package com.starenterprisesolutions.fintechplatform.investment.integration;

import com.starenterprisesolutions.fintechplatform.investment.integration.dtos.*;
import com.starenterprisesolutions.fintechplatform.shared.exception.ExternalServiceException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
@RequiredArgsConstructor
@Slf4j
public class AlpacaClient {

    private final WebClient.Builder webClientBuilder;
    private final AlpacaConfig alpacaConfig;
    
    public AlpacaAccountResponse createAccount(AlpacaAccountRequest request) {
        log.info("Creating Alpaca account for user: {}", request.getContact().getEmailAddress());
        
        try {
            return webClientBuilder.build()
                .post()
                .uri(alpacaConfig.getBaseUrl() + "/v1/accounts")
                .headers(headers -> {
                    headers.add("APCA-API-KEY-ID", alpacaConfig.getApiKey());
                    headers.add("APCA-API-SECRET-KEY", alpacaConfig.getApiSecret());
                    headers.add("Content-Type", "application/json");
                })
                .bodyValue(request)
                .retrieve()
                .bodyToMono(AlpacaAccountResponse.class)
                .onErrorMap(ex -> new ExternalServiceException("Failed to create Alpaca account", ex))
                .block();
        } catch (Exception e) {
            log.error("Error creating Alpaca account", e);
            throw new ExternalServiceException("Alpaca service temporarily unavailable", e);
        }
    }
    
    public AlpacaAccountResponse getAccount(String accountId) {
        log.debug("Fetching Alpaca account: {}", accountId);
        
        try {
            return webClientBuilder.build()
                .get()
                .uri(alpacaConfig.getBaseUrl() + "/v1/accounts/" + accountId)
                .headers(headers -> {
                    headers.add("APCA-API-KEY-ID", alpacaConfig.getApiKey());
                    headers.add("APCA-API-SECRET-KEY", alpacaConfig.getApiSecret());
                    headers.add("Accept", "application/json");
                })
                .retrieve()
                .bodyToMono(AlpacaAccountResponse.class)
                .onErrorMap(ex -> new ExternalServiceException("Failed to fetch account", ex))
                .block();
        } catch (Exception e) {
            log.error("Error fetching Alpaca account: {}", accountId, e);
            throw new ExternalServiceException("Failed to fetch account", e);
        }
    }
    
    public AlpacaOrderResponse placeOrder(String accountId, AlpacaOrderRequest request) {
        log.info("Placing order for account {}: {} {} {}", 
            accountId, request.getSide(), request.getQty(), request.getSymbol());
        
        try {
            return webClientBuilder.build()
                .post()
                .uri(alpacaConfig.getBaseUrl() + "/v1/trading/accounts/" + accountId + "/orders")
                .headers(headers -> {
                    headers.add("APCA-API-KEY-ID", alpacaConfig.getApiKey());
                    headers.add("APCA-API-SECRET-KEY", alpacaConfig.getApiSecret());
                    headers.add("Content-Type", "application/json");
                })
                .bodyValue(request)
                .retrieve()
                .bodyToMono(AlpacaOrderResponse.class)
                .onErrorMap(ex -> new ExternalServiceException("Failed to place order", ex))
                .block();
        } catch (Exception e) {
            log.error("Error placing order", e);
            throw new ExternalServiceException("Failed to place order", e);
        }
    }
    
    public AlpacaOrdersResponse[] getOrders(String accountId, String status, Integer limit) {
        log.debug("Fetching orders for account: {} with status: {}", accountId, status);
        
        try {
            return webClientBuilder.build()
                .get()
                .uri(uriBuilder -> uriBuilder
                    .scheme("https")
                    .host(alpacaConfig.getBaseUrl().replace("https://", ""))
                    .path("/v1/trading/accounts/" + accountId + "/orders")
                    .queryParam("status", status != null ? status : "open")
                    .queryParam("limit", limit != null ? limit : 50)
                    .build())
                .headers(headers -> {
                    headers.add("APCA-API-KEY-ID", alpacaConfig.getApiKey());
                    headers.add("APCA-API-SECRET-KEY", alpacaConfig.getApiSecret());
                    headers.add("Accept", "application/json");
                })
                .retrieve()
                .bodyToMono(AlpacaOrdersResponse[].class)
                .onErrorReturn(new AlpacaOrdersResponse[0])
                .block();
        } catch (Exception e) {
            log.error("Error fetching orders for account: {}", accountId, e);
            return new AlpacaOrdersResponse[0];
        }
    }
    
    public AlpacaPositionResponse[] getPositions(String accountId) {
        log.debug("Fetching positions for account: {}", accountId);
        
        try {
            return webClientBuilder.build()
                .get()
                .uri(alpacaConfig.getBaseUrl() + "/v1/trading/accounts/" + accountId + "/positions")
                .headers(headers -> {
                    headers.add("APCA-API-KEY-ID", alpacaConfig.getApiKey());
                    headers.add("APCA-API-SECRET-KEY", alpacaConfig.getApiSecret());
                    headers.add("Accept", "application/json");
                })
                .retrieve()
                .bodyToMono(AlpacaPositionResponse[].class)
                .onErrorReturn(new AlpacaPositionResponse[0])
                .block();
        } catch (Exception e) {
            log.error("Error fetching positions for account: {}", accountId, e);
            return new AlpacaPositionResponse[0];
        }
    }
    
    public AlpacaAssetResponse[] getAssets(String status, String assetClass) {
        log.debug("Fetching assets with status: {} and class: {}", status, assetClass);
        
        try {
            return webClientBuilder.build()
                .get()
                .uri(uriBuilder -> uriBuilder
                    .scheme("https")
                    .host(alpacaConfig.getBaseUrl().replace("https://", ""))
                    .path("/v1/assets")
                    .queryParam("status", status != null ? status : "all")
                    .queryParam("asset_class", assetClass != null ? assetClass : "us_equity")
                    .build())
                .headers(headers -> {
                    headers.add("APCA-API-KEY-ID", alpacaConfig.getApiKey());
                    headers.add("APCA-API-SECRET-KEY", alpacaConfig.getApiSecret());
                    headers.add("Accept", "application/json");
                })
                .retrieve()
                .bodyToMono(AlpacaAssetResponse[].class)
                .onErrorReturn(new AlpacaAssetResponse[0])
                .block();
        } catch (Exception e) {
            log.error("Error fetching assets", e);
            return new AlpacaAssetResponse[0];
        }
    }
    
    public AlpacaAssetResponse getAsset(String symbol) {
        log.debug("Fetching asset: {}", symbol);
        
        try {
            return webClientBuilder.build()
                .get()
                .uri(alpacaConfig.getBaseUrl() + "/v1/assets/" + symbol)
                .headers(headers -> {
                    headers.add("APCA-API-KEY-ID", alpacaConfig.getApiKey());
                    headers.add("APCA-API-SECRET-KEY", alpacaConfig.getApiSecret());
                    headers.add("Accept", "application/json");
                })
                .retrieve()
                .bodyToMono(AlpacaAssetResponse.class)
                .onErrorReturn(AlpacaAssetResponse.builder().build())
                .block();
        } catch (Exception e) {
            log.error("Error fetching asset: {}", symbol, e);
            return AlpacaAssetResponse.builder().build();
        }
    }
    
    public AlpacaClockResponse getClock() {
        log.debug("Fetching market clock");
        
        try {
            return webClientBuilder.build()
                .get()
                .uri(alpacaConfig.getBaseUrl() + "/v1/clock")
                .headers(headers -> {
                    headers.add("APCA-API-KEY-ID", alpacaConfig.getApiKey());
                    headers.add("APCA-API-SECRET-KEY", alpacaConfig.getApiSecret());
                    headers.add("Accept", "application/json");
                })
                .retrieve()
                .bodyToMono(AlpacaClockResponse.class)
                .onErrorReturn(AlpacaClockResponse.builder().isOpen(false).build())
                .block();
        } catch (Exception e) {
            log.error("Error fetching market clock", e);
            return AlpacaClockResponse.builder().isOpen(false).build();
        }
    }
    
    public AlpacaCalendarResponse[] getCalendar(String start, String end) {
        log.debug("Fetching market calendar from {} to {}", start, end);
        
        try {
            return webClientBuilder.build()
                .get()
                .uri(uriBuilder -> uriBuilder
                    .scheme("https")
                    .host(alpacaConfig.getBaseUrl().replace("https://", ""))
                    .path("/v1/calendar")
                    .queryParam("start", start)
                    .queryParam("end", end)
                    .build())
                .headers(headers -> {
                    headers.add("APCA-API-KEY-ID", alpacaConfig.getApiKey());
                    headers.add("APCA-API-SECRET-KEY", alpacaConfig.getApiSecret());
                    headers.add("Accept", "application/json");
                })
                .retrieve()
                .bodyToMono(AlpacaCalendarResponse[].class)
                .onErrorReturn(new AlpacaCalendarResponse[0])
                .block();
        } catch (Exception e) {
            log.error("Error fetching calendar", e);
            return new AlpacaCalendarResponse[0];
        }
    }
    
    public void cancelOrder(String accountId, String orderId) {
        log.info("Cancelling order {} for account {}", orderId, accountId);
        
        try {
            webClientBuilder.build()
                .delete()
                .uri(alpacaConfig.getBaseUrl() + "/v1/trading/accounts/" + accountId + "/orders/" + orderId)
                .headers(headers -> {
                    headers.add("APCA-API-KEY-ID", alpacaConfig.getApiKey());
                    headers.add("APCA-API-SECRET-KEY", alpacaConfig.getApiSecret());
                })
                .retrieve()
                .bodyToMono(Void.class)
                .block();
        } catch (Exception e) {
            log.error("Error cancelling order {} for account {}", orderId, accountId, e);
            throw new ExternalServiceException("Failed to cancel order", e);
        }
    }
}