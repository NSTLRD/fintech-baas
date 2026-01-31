package com.starenterprisesolutions.fintechplatform.advisor.config;

import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

@Configuration
@EnableScheduling
public class AIConfiguration {
    
    @Bean
    public RestTemplate restTemplate(RestTemplateBuilder builder) {
        return builder
            .connectTimeout(Duration.ofSeconds(10))
            .readTimeout(Duration.ofSeconds(60)) // OpenAI can take time to respond
            .additionalInterceptors((request, body, execution) -> {
                request.getHeaders().add("User-Agent", "Fintech-Platform-AI-Advisor/1.0");
                return execution.execute(request, body);
            })
            .build();
    }
    
    // ObjectMapper bean removed - using shared configuration from JacksonConfig
}