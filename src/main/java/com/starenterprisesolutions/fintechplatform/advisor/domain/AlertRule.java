package com.starenterprisesolutions.fintechplatform.advisor.domain;

import com.starenterprisesolutions.fintechplatform.shared.audit.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "alert_rules", schema = "advisor_schema")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = false)
public class AlertRule extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @JdbcTypeCode(SqlTypes.UUID)
    @Column(name = "rule_id")
    private UUID ruleId;

    @Column(name = "user_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID userId;

    @Column(name = "symbol", nullable = false)
    private String symbol;

    @Column(name = "rule_name", nullable = false)
    private String ruleName;

    @Enumerated(EnumType.STRING)
    @Column(name = "rule_type", nullable = false)
    private RuleType ruleType;

    @Column(name = "threshold_value", precision = 10, scale = 4)
    private BigDecimal thresholdValue;

    @Column(name = "timeframe")
    private String timeframe; // 1D, 1H, 15M, etc.

    @Enumerated(EnumType.STRING)
    @Column(name = "condition", nullable = false)
    private ConditionType condition; // ABOVE, BELOW, EQUALS, CROSSES_UP, CROSSES_DOWN

    @ElementCollection(targetClass = DeliveryMethod.class)
    @CollectionTable(name = "alert_delivery_methods", schema = "advisor_schema", joinColumns = @JoinColumn(name = "rule_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "delivery_method")
    @Builder.Default
    private Set<DeliveryMethod> deliveryMethods = Set.of(DeliveryMethod.PUSH);

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "last_triggered_at")
    private LocalDateTime lastTriggeredAt;

    @Column(name = "trigger_count")
    @Builder.Default
    private Integer triggerCount = 0;

    @Column(name = "cooldown_minutes")
    @Builder.Default
    private Integer cooldownMinutes = 60; // Prevent spam

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    public enum RuleType {
        RSI_BELOW, RSI_ABOVE,
        PRICE_BELOW, PRICE_ABOVE,
        SMA_CROSS_UP, SMA_CROSS_DOWN,
        VOLUME_SPIKE,
        MACD_BULLISH, MACD_BEARISH,
        SUPPORT_BREAK, RESISTANCE_BREAK,
        VOLATILITY_SPIKE
    }

    public enum ConditionType {
        ABOVE, BELOW, EQUALS, CROSSES_UP, CROSSES_DOWN
    }

    public enum DeliveryMethod {
        PUSH, EMAIL, SMS, IN_APP
    }

    public boolean canTrigger() {
        if (!isActive)
            return false;
        if (lastTriggeredAt == null)
            return true;

        return lastTriggeredAt.plusMinutes(cooldownMinutes).isBefore(LocalDateTime.now());
    }

    public void markTriggered() {
        this.lastTriggeredAt = LocalDateTime.now();
        this.triggerCount++;
    }
}