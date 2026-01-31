package com.starenterprisesolutions.fintechplatform.advisor.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface AlertRuleRepository extends JpaRepository<AlertRule, UUID> {
    
    List<AlertRule> findByUserIdOrderByCreatedAtDesc(UUID userId);
    
    List<AlertRule> findByUserIdAndIsActiveOrderByCreatedAtDesc(UUID userId, Boolean isActive);
    
    List<AlertRule> findBySymbolAndIsActive(String symbol, Boolean isActive);
    
    @Query("SELECT a FROM AlertRule a WHERE a.isActive = true")
    List<AlertRule> findAllActiveRules();
    
    @Query("SELECT a FROM AlertRule a WHERE a.userId = :userId AND a.symbol = :symbol AND a.ruleType = :ruleType AND a.isActive = true")
    List<AlertRule> findActiveUserRulesBySymbolAndType(@Param("userId") UUID userId, 
                                                      @Param("symbol") String symbol, 
                                                      @Param("ruleType") AlertRule.RuleType ruleType);
    
    @Query("SELECT COUNT(a) FROM AlertRule a WHERE a.userId = :userId AND a.isActive = true")
    long countActiveRulesByUser(@Param("userId") UUID userId);
}