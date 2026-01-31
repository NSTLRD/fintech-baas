package com.starenterprisesolutions.fintechplatform.advisor.handlers;

import com.starenterprisesolutions.fintechplatform.advisor.domain.AlertRule;
import com.starenterprisesolutions.fintechplatform.advisor.domain.AlertRuleRepository;
import com.starenterprisesolutions.fintechplatform.advisor.queries.GetUserAlertsQuery;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class GetUserAlertsQueryHandler {
    
    private final AlertRuleRepository alertRuleRepository;
    
    @Transactional(readOnly = true)
    public List<AlertRule> handle(GetUserAlertsQuery query) {
        log.debug("Getting alerts for user: {}", query.getUserId());
        
        List<AlertRule> alerts;
        
        if (query.getActiveOnly()) {
            alerts = alertRuleRepository.findByUserIdAndIsActiveOrderByCreatedAtDesc(query.getUserId(), true);
        } else {
            alerts = alertRuleRepository.findByUserIdOrderByCreatedAtDesc(query.getUserId());
        }
        
        // Apply symbol filter if provided
        if (query.getSymbol() != null) {
            alerts = alerts.stream()
                .filter(alert -> alert.getSymbol().equalsIgnoreCase(query.getSymbol()))
                .collect(Collectors.toList());
        }
        
        return alerts;
    }
}