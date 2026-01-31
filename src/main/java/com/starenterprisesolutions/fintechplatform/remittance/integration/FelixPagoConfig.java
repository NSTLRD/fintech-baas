package com.starenterprisesolutions.fintechplatform.remittance.integration;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "felix-pago")
@Data
public class FelixPagoConfig {
    private String apiKey;
    private String baseUrl;
    private String webhookSecret;
}