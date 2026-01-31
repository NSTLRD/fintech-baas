package com.starenterprisesolutions.fintechplatform.advisor.commands;

import com.starenterprisesolutions.fintechplatform.advisor.domain.AlertRule;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Set;
import java.util.UUID;

@Data
@Builder
public class CreateAlertRuleCommand {
    
    private UUID userId;
    private String symbol;
    private AlertRule.RuleType ruleType;
    private BigDecimal thresholdValue;
    private String timeframe;
    private AlertRule.ConditionType condition;
    private Set<AlertRule.DeliveryMethod> deliveryMethods;
    private String description;
    private String correlationId;
}