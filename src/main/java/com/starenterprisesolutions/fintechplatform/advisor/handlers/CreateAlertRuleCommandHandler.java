package com.starenterprisesolutions.fintechplatform.advisor.handlers;

import com.starenterprisesolutions.fintechplatform.advisor.commands.CreateAlertRuleCommand;
import com.starenterprisesolutions.fintechplatform.advisor.domain.AlertRule;
import com.starenterprisesolutions.fintechplatform.advisor.domain.AlertRuleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class CreateAlertRuleCommandHandler {
    
    private final AlertRuleRepository alertRuleRepository;
    private static final long MAX_ALERTS_PER_USER = 50;
    
    @Transactional
    public UUID handle(CreateAlertRuleCommand command) {
        log.info("Creating alert rule for user: {} on symbol: {}", command.getUserId(), command.getSymbol());
        
        // Check user alert limits
        long userAlertCount = alertRuleRepository.countActiveRulesByUser(command.getUserId());
        if (userAlertCount >= MAX_ALERTS_PER_USER) {
            throw new IllegalStateException("User has reached maximum number of active alerts (" + MAX_ALERTS_PER_USER + ")");
        }
        
        // Check for duplicate rules
        var existingRules = alertRuleRepository.findActiveUserRulesBySymbolAndType(
            command.getUserId(), 
            command.getSymbol(), 
            command.getRuleType()
        );
        
        if (!existingRules.isEmpty()) {
            throw new IllegalStateException("Similar alert rule already exists for this symbol and rule type");
        }
        
        // Generate rule name if not provided
        String ruleName = generateRuleName(command);
        
        AlertRule alertRule = AlertRule.builder()
            .userId(command.getUserId())
            .symbol(command.getSymbol())
            .ruleName(ruleName)
            .ruleType(command.getRuleType())
            .thresholdValue(command.getThresholdValue())
            .timeframe(command.getTimeframe())
            .condition(command.getCondition())
            .deliveryMethods(command.getDeliveryMethods())
            .description(command.getDescription())
            .isActive(true)
            .triggerCount(0)
            .cooldownMinutes(60) // Default cooldown
            .build();
            
        alertRule = alertRuleRepository.save(alertRule);
        
        log.info("Alert rule created with ID: {} for user: {}", alertRule.getRuleId(), command.getUserId());
        return alertRule.getRuleId();
    }
    
    private String generateRuleName(CreateAlertRuleCommand command) {
        if (command.getDescription() != null && !command.getDescription().trim().isEmpty()) {
            return command.getDescription().trim();
        }
        
        return String.format("%s %s %s %.2f", 
            command.getSymbol(),
            command.getRuleType().name().replace("_", " "),
            command.getCondition().name().toLowerCase(),
            command.getThresholdValue()
        );
    }
}