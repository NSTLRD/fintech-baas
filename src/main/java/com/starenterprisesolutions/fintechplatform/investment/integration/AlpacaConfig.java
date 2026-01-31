package com.starenterprisesolutions.fintechplatform.investment.integration;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "alpaca")
@Data
public class AlpacaConfig {
    private String apiKey;
    private String apiSecret;
    private String baseUrl;
    private Boolean paper = true; // sandbox mode
}