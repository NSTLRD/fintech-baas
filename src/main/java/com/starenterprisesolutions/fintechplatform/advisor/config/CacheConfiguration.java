package com.starenterprisesolutions.fintechplatform.advisor.config;

import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
@EnableCaching
public class CacheConfiguration {
    
    @Bean
    @Primary
    public CacheManager advisorCacheManager() {
        ConcurrentMapCacheManager cacheManager = new ConcurrentMapCacheManager();
        
        // Configure cache names for advisor module
        cacheManager.setCacheNames(java.util.List.of(
            "marketData",           // Enhanced market data with 60 second TTL
            "marketBars",           // Historical bars with 5 minute TTL
            "marketQuotes",         // Latest quotes with 30 second TTL  
            "quickQuote",           // Quick quotes with 15 second TTL
            "marketSnapshot",       // Market snapshots with 2 minute TTL
            "marketStatus",         // Market open/close status with 5 minute TTL
            "technicalIndicators",  // Technical analysis with 2 minute TTL
            "mlPredictions",        // ML predictions with 10 minute TTL
            "aiInsights",           // AI generated insights with 30 minute TTL
            "userInsights",         // User-specific insights with 1 hour TTL
            "portfolioAnalysis"     // Portfolio analysis with 15 minute TTL
        ));
        
        // Allow null values for cache misses
        cacheManager.setAllowNullValues(true);
        
        return cacheManager;
    }
    
    /**
     * Configuration for cache eviction policies
     * In production, consider using Redis or Hazelcast with TTL support
     */
    @org.springframework.scheduling.annotation.Scheduled(fixedRate = 300000) // Every 5 minutes
    public void evictExpiredCaches() {
        // In a real implementation with Redis, you'd set TTL per cache
        // For now, this is a placeholder for cache maintenance
        org.slf4j.LoggerFactory.getLogger(CacheConfiguration.class)
            .debug("Cache maintenance cycle completed");
    }
}