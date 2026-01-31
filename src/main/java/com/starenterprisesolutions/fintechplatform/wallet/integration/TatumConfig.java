package com.starenterprisesolutions.fintechplatform.wallet.integration;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "tatum")
@Data
public class TatumConfig {
    private String apiKey;
    private String baseUrl;
    private String testnet = "true";
}