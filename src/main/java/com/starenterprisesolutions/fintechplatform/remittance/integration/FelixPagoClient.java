package com.starenterprisesolutions.fintechplatform.remittance.integration;

import com.starenterprisesolutions.fintechplatform.remittance.integration.dtos.FelixPagoSendRequest;
import com.starenterprisesolutions.fintechplatform.remittance.integration.dtos.FelixPagoTransactionResponse;
import com.starenterprisesolutions.fintechplatform.shared.exception.ExternalServiceException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
@RequiredArgsConstructor
@Slf4j
public class FelixPagoClient {

    private final WebClient.Builder webClientBuilder;
    private final FelixPagoConfig felixPagoConfig;
    
    public FelixPagoTransactionResponse createTransaction(FelixPagoSendRequest request) {
        log.info("Creating Felix Pago transaction: {} {} for {}", 
            request.getAmount(), request.getCurrency(), request.getBeneficiaryName());
        
        try {
            return webClientBuilder.build()
                .post()
                .uri(felixPagoConfig.getBaseUrl() + "/api/v2/transactions")
                .header("Authorization", "Bearer " + felixPagoConfig.getApiKey())
                .header("Content-Type", "application/json")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(FelixPagoTransactionResponse.class)
                .onErrorMap(ex -> new ExternalServiceException("Failed to create Felix Pago transaction", ex))
                .block();
        } catch (Exception e) {
            log.error("Error creating Felix Pago transaction", e);
            throw new ExternalServiceException("Felix Pago service temporarily unavailable", e);
        }
    }
    
    public FelixPagoTransactionResponse getTransaction(String transactionId) {
        log.debug("Getting transaction from Felix Pago: {}", transactionId);
        
        try {
            return webClientBuilder.build()
                .get()
                .uri(felixPagoConfig.getBaseUrl() + "/api/v2/transactions/" + transactionId)
                .header("Authorization", "Bearer " + felixPagoConfig.getApiKey())
                .retrieve()
                .bodyToMono(FelixPagoTransactionResponse.class)
                .onErrorMap(ex -> new ExternalServiceException("Failed to get transaction", ex))
                .block();
        } catch (Exception e) {
            log.error("Error getting transaction: {}", transactionId, e);
            throw new ExternalServiceException("Failed to get transaction", e);
        }
    }
    
    public FelixPagoTransactionResponse searchByReference(String externalTransactionId) {
        log.debug("Searching Felix Pago transaction by reference: {}", externalTransactionId);
        
        try {
            return webClientBuilder.build()
                .get()
                .uri(uriBuilder -> uriBuilder
                    .path(felixPagoConfig.getBaseUrl() + "/api/v2/transactions/search")
                    .queryParam("reference", externalTransactionId)
                    .build())
                .header("Authorization", "Bearer " + felixPagoConfig.getApiKey())
                .retrieve()
                .bodyToMono(FelixPagoTransactionResponse.class)
                .onErrorMap(ex -> new ExternalServiceException("Failed to search transaction", ex))
                .block();
        } catch (Exception e) {
            log.error("Error searching transaction by reference: {}", externalTransactionId, e);
            throw new ExternalServiceException("Failed to search transaction", e);
        }
    }
}