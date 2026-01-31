package com.starenterprisesolutions.fintechplatform;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication
@EnableAsync
@EnableScheduling
@EnableTransactionManagement
@EnableConfigurationProperties
@Slf4j
public class FintechPlatformApplication {

    public static void main(String[] args) {
        log.info("Starting Fintech Platform Application...");
        SpringApplication.run(FintechPlatformApplication.class, args);
        log.info("Fintech Platform Application started successfully!");
    }
}
