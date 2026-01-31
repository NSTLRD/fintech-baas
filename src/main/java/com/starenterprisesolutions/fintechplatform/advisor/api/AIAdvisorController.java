package com.starenterprisesolutions.fintechplatform.advisor.api;

import com.starenterprisesolutions.fintechplatform.advisor.commands.*;
import com.starenterprisesolutions.fintechplatform.advisor.domain.AlertRule;
import com.starenterprisesolutions.fintechplatform.advisor.domain.Insight;
import com.starenterprisesolutions.fintechplatform.advisor.dtos.*;
import com.starenterprisesolutions.fintechplatform.advisor.handlers.*;
import com.starenterprisesolutions.fintechplatform.advisor.queries.*;
import com.starenterprisesolutions.fintechplatform.advisor.services.AIAdvisorHealthService;
import com.starenterprisesolutions.fintechplatform.shared.correlation.CorrelationIdHolder;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/ai-advisor")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "AI Advisor", description = "AI-powered investment insights and advisory services")
@SecurityRequirement(name = "bearerAuth")
public class AIAdvisorController {
    
    private final GenerateMarketInsightCommandHandler marketInsightHandler;
    private final CreateAlertRuleCommandHandler createAlertHandler;
    private final GetUserInsightsQueryHandler getUserInsightsHandler;
    private final GetUserAlertsQueryHandler getUserAlertsHandler;
    private final AIAdvisorHealthService healthService;
    
    @GetMapping("/health")
    @Operation(summary = "Get AI advisor service health status")
    public ResponseEntity<HealthResponseDto> getHealth() {
        HealthResponseDto health = healthService.checkHealth();
        return ResponseEntity.ok(health);
    }
    
    @PostMapping("/insights/market")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Generate market insight for a symbol")
    public ResponseEntity<MarketInsightResponseDto> generateMarketInsight(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody MarketInsightRequestDto request) {
        
        UUID userId = UUID.fromString(jwt.getSubject());
        
        GenerateMarketInsightCommand command = GenerateMarketInsightCommand.builder()
            .userId(userId)
            .symbol(request.getSymbol().toUpperCase())
            .timeframe(request.getTimeframe())
            .lookbackDays(request.getLookbackDays())
            .userContext(mapToUserContext(request.getUserContext()))
            .correlationId(CorrelationIdHolder.getCurrentCorrelationId())
            .build();
            
        MarketInsightResponseDto response = marketInsightHandler.handle(command);
        
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/insights/portfolio")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Generate portfolio analysis and recommendations")
    public ResponseEntity<PortfolioInsightResponseDto> generatePortfolioInsight(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody PortfolioInsightRequestDto request) {
        
        UUID userId = UUID.fromString(jwt.getSubject());
        
        if (!userId.equals(request.getUserId())) {
            return ResponseEntity.status(403).build();
        }
        
        // TODO: Implement portfolio insight generation
        throw new UnsupportedOperationException("Portfolio insights not yet implemented");
    }
    
    @PostMapping("/trade-ideas")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Generate trade ideas for a symbol")
    public ResponseEntity<TradeIdeaResponseDto> generateTradeIdea(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody TradeIdeaRequestDto request) {
        
        UUID userId = UUID.fromString(jwt.getSubject());
        
        // TODO: Implement trade idea generation
        throw new UnsupportedOperationException("Trade ideas not yet implemented");
    }
    
    @PostMapping("/chat")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Chat with AI advisor")
    public ResponseEntity<ChatResponseDto> chat(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody ChatRequestDto request) {
        
        UUID userId = UUID.fromString(jwt.getSubject());
        
        if (!userId.equals(request.getUserId())) {
            return ResponseEntity.status(403).build();
        }
        
        // TODO: Implement chat functionality
        throw new UnsupportedOperationException("Chat not yet implemented");
    }
    
    @PostMapping("/explain/order")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Explain order before execution")
    public ResponseEntity<ExplainOrderResponseDto> explainOrder(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody ExplainOrderRequestDto request) {
        
        // TODO: Implement order explanation
        throw new UnsupportedOperationException("Order explanation not yet implemented");
    }
    
    @PostMapping("/alerts")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Create intelligent alert")
    public ResponseEntity<String> createAlert(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CreateAlertRequestDto request) {
        
        UUID userId = UUID.fromString(jwt.getSubject());
        
        if (!userId.equals(request.getUserId())) {
            return ResponseEntity.status(403).build();
        }
        
        CreateAlertRuleCommand command = CreateAlertRuleCommand.builder()
            .userId(userId)
            .symbol(request.getSymbol().toUpperCase())
            .ruleType(mapToAlertRuleType(request.getRuleType()))
            .thresholdValue(request.getThresholdValue())
            .timeframe(request.getTimeframe())
            .condition(mapToConditionType(request.getCondition()))
            .deliveryMethods(mapToDeliveryMethods(request.getDelivery()))
            .description(request.getDescription())
            .correlationId(CorrelationIdHolder.getCurrentCorrelationId())
            .build();
            
        UUID alertId = createAlertHandler.handle(command);
        
        return ResponseEntity.ok(alertId.toString());
    }
    
    @GetMapping("/alerts")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get user's alerts")
    public ResponseEntity<List<AlertRule>> getUserAlerts(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) String symbol,
            @RequestParam(defaultValue = "true") Boolean activeOnly) {
        
        UUID userId = UUID.fromString(jwt.getSubject());
        
        GetUserAlertsQuery query = GetUserAlertsQuery.builder()
            .userId(userId)
            .symbol(symbol)
            .activeOnly(activeOnly)
            .build();
            
        List<AlertRule> alerts = getUserAlertsHandler.handle(query);
        
        return ResponseEntity.ok(alerts);
    }
    
    @DeleteMapping("/alerts/{alertId}")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Delete alert")
    public ResponseEntity<Void> deleteAlert(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID alertId) {
        
        // TODO: Implement alert deletion with ownership check
        throw new UnsupportedOperationException("Alert deletion not yet implemented");
    }
    
    @GetMapping("/insights")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get user's insights")
    public ResponseEntity<Page<Insight>> getUserInsights(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) String symbol,
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(defaultValue = "false") Boolean includeArchived) {
        
        UUID userId = UUID.fromString(jwt.getSubject());
        
        GetUserInsightsQuery query = GetUserInsightsQuery.builder()
            .userId(userId)
            .symbol(symbol)
            .insightType(type)
            .page(page)
            .size(size)
            .includeArchived(includeArchived)
            .build();
            
        Page<Insight> insights = getUserInsightsHandler.handle(query);
        
        return ResponseEntity.ok(insights);
    }
    
    // Helper mapping methods
    private GenerateMarketInsightCommand.UserContext mapToUserContext(MarketInsightRequestDto.UserContextDto dto) {
        if (dto == null) return null;
        
        return GenerateMarketInsightCommand.UserContext.builder()
            .riskProfile(dto.getRiskProfile().name())
            .horizon(dto.getHorizon().name())
            .goal(dto.getGoal())
            .build();
    }
    
    private com.starenterprisesolutions.fintechplatform.advisor.domain.AlertRule.RuleType mapToAlertRuleType(CreateAlertRequestDto.RuleType type) {
        return com.starenterprisesolutions.fintechplatform.advisor.domain.AlertRule.RuleType.valueOf(type.name());
    }
    
    private com.starenterprisesolutions.fintechplatform.advisor.domain.AlertRule.ConditionType mapToConditionType(CreateAlertRequestDto.ConditionType condition) {
        return com.starenterprisesolutions.fintechplatform.advisor.domain.AlertRule.ConditionType.valueOf(condition.name());
    }
    
    private Set<com.starenterprisesolutions.fintechplatform.advisor.domain.AlertRule.DeliveryMethod> mapToDeliveryMethods(List<CreateAlertRequestDto.DeliveryMethod> methods) {
        return methods.stream()
            .map(method -> com.starenterprisesolutions.fintechplatform.advisor.domain.AlertRule.DeliveryMethod.valueOf(method.name()))
            .collect(java.util.stream.Collectors.toSet());
    }
}