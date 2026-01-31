package com.starenterprisesolutions.fintechplatform.advisor.integration;

import com.starenterprisesolutions.fintechplatform.advisor.integration.dtos.AlpacaBarResponse;
import com.starenterprisesolutions.fintechplatform.advisor.integration.dtos.AlpacaQuoteResponse;
import com.starenterprisesolutions.fintechplatform.investment.integration.AlpacaConfig;
import com.starenterprisesolutions.fintechplatform.shared.exception.ExternalServiceException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class AlpacaMarketDataClient {
    
    private final WebClient.Builder webClientBuilder;
    private final AlpacaConfig alpacaConfig;
    
    private static final String DATA_BASE_URL = "https://data.alpaca.markets";
    
    @Cacheable(value = "marketBars", key = "#symbol + #timeframe + #start + #end")
    public AlpacaBarResponse getBars(String symbol, String timeframe, LocalDate start, LocalDate end) {
        log.info("Fetching bars for symbol: {} timeframe: {} from {} to {}", symbol, timeframe, start, end);
        
        String uri = UriComponentsBuilder.fromHttpUrl(DATA_BASE_URL)
            .path("/v2/stocks/{symbol}/bars")
            .queryParam("timeframe", timeframe)
            .queryParam("start", start.format(DateTimeFormatter.ISO_LOCAL_DATE))
            .queryParam("end", end.format(DateTimeFormatter.ISO_LOCAL_DATE))
            .queryParam("adjustment", "raw")
            .queryParam("page_token", "")
            .queryParam("sort", "asc")
            .buildAndExpand(symbol)
            .toUriString();
        
        try {
            var response = webClientBuilder.build()
                .get()
                .uri(uri)
                .headers(headers -> {
                    headers.add("APCA-API-KEY-ID", alpacaConfig.getApiKey());
                    headers.add("APCA-API-SECRET-KEY", alpacaConfig.getApiSecret());
                })
                .retrieve()
                .bodyToMono(Map.class)
                .onErrorMap(ex -> new ExternalServiceException("Failed to fetch market bars from Alpaca", ex))
                .block();
            
            return convertToBarResponse(symbol, response);
            
        } catch (Exception e) {
            log.error("Error fetching market bars for symbol: {}", symbol, e);
            throw new ExternalServiceException("Market data service temporarily unavailable", e);
        }
    }
    
    @Cacheable(value = "marketQuotes", key = "#symbol")
    public AlpacaQuoteResponse getLatestQuote(String symbol) {
        log.debug("Fetching latest quote for symbol: {}", symbol);
        
        String uri = UriComponentsBuilder.fromHttpUrl(DATA_BASE_URL)
            .path("/v2/stocks/{symbol}/quotes/latest")
            .buildAndExpand(symbol)
            .toUriString();
        
        try {
            var response = webClientBuilder.build()
                .get()
                .uri(uri)
                .headers(headers -> {
                    headers.add("APCA-API-KEY-ID", alpacaConfig.getApiKey());
                    headers.add("APCA-API-SECRET-KEY", alpacaConfig.getApiSecret());
                })
                .retrieve()
                .bodyToMono(Map.class)
                .onErrorMap(ex -> new ExternalServiceException("Failed to fetch quote from Alpaca", ex))
                .block();
            
            return convertToQuoteResponse(symbol, response);
            
        } catch (Exception e) {
            log.error("Error fetching quote for symbol: {}", symbol, e);
            throw new ExternalServiceException("Quote service temporarily unavailable", e);
        }
    }
    
    @Cacheable(value = "marketSnapshot", key = "#symbol")
    public Map<String, Object> getSnapshot(String symbol) {
        log.debug("Fetching snapshot for symbol: {}", symbol);
        
        String uri = UriComponentsBuilder.fromHttpUrl(DATA_BASE_URL)
            .path("/v2/stocks/{symbol}/snapshot")
            .buildAndExpand(symbol)
            .toUriString();
        
        try {
            return webClientBuilder.build()
                .get()
                .uri(uri)
                .headers(headers -> {
                    headers.add("APCA-API-KEY-ID", alpacaConfig.getApiKey());
                    headers.add("APCA-API-SECRET-KEY", alpacaConfig.getApiSecret());
                })
                .retrieve()
                .bodyToMono(Map.class)
                .onErrorMap(ex -> new ExternalServiceException("Failed to fetch snapshot from Alpaca", ex))
                .block();
            
        } catch (Exception e) {
            log.error("Error fetching snapshot for symbol: {}", symbol, e);
            throw new ExternalServiceException("Snapshot service temporarily unavailable", e);
        }
    }
    
    public boolean isMarketOpen() {
        log.debug("Checking if market is open");
        
        String uri = UriComponentsBuilder.fromHttpUrl(DATA_BASE_URL)
            .path("/v2/clock")
            .toUriString();
        
        try {
            var response = webClientBuilder.build()
                .get()
                .uri(uri)
                .headers(headers -> {
                    headers.add("APCA-API-KEY-ID", alpacaConfig.getApiKey());
                    headers.add("APCA-API-SECRET-KEY", alpacaConfig.getApiSecret());
                })
                .retrieve()
                .bodyToMono(Map.class)
                .block();
            
            return Boolean.TRUE.equals(response.get("is_open"));
            
        } catch (Exception e) {
            log.error("Error checking market status", e);
            return false; // Default to market closed on error
        }
    }
    
    private AlpacaBarResponse convertToBarResponse(String symbol, Map<String, Object> response) {
        // TODO: Implement proper conversion from Alpaca API response to our DTO
        AlpacaBarResponse barResponse = new AlpacaBarResponse();
        barResponse.setSymbol(symbol);
        // This is a simplified implementation - you'll need to properly parse the Alpaca response
        return barResponse;
    }
    
    private AlpacaQuoteResponse convertToQuoteResponse(String symbol, Map<String, Object> response) {
        // TODO: Implement proper conversion from Alpaca API response to our DTO
        AlpacaQuoteResponse quoteResponse = new AlpacaQuoteResponse();
        quoteResponse.setSymbol(symbol);
        // This is a simplified implementation - you'll need to properly parse the Alpaca response
        return quoteResponse;
    }
}