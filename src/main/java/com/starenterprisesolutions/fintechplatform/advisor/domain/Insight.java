package com.starenterprisesolutions.fintechplatform.advisor.domain;

import com.starenterprisesolutions.fintechplatform.shared.audit.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "insights", schema = "advisor_schema")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = false)
public class Insight extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @JdbcTypeCode(SqlTypes.UUID)
    @Column(name = "insight_id")
    private UUID insightId;

    @Column(name = "user_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID userId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id")
    private AdvisorSession session;

    @Column(name = "symbol")
    private String symbol;

    @Enumerated(EnumType.STRING)
    @Column(name = "insight_type", nullable = false)
    private InsightType insightType;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "summary", nullable = false, columnDefinition = "TEXT")
    private String summary;

    @Column(name = "detailed_analysis", columnDefinition = "TEXT")
    private String detailedAnalysis;

    @Column(name = "scenarios", columnDefinition = "TEXT")
    private String scenarios; // JSON array of scenarios

    @Column(name = "indicators_data", columnDefinition = "TEXT")
    private String indicatorsData; // JSON object with technical indicators

    @Enumerated(EnumType.STRING)
    @Column(name = "risk_level")
    private RiskLevel riskLevel;

    @Column(name = "risk_reasons", columnDefinition = "TEXT")
    private String riskReasons; // JSON array of risk factors

    @Column(name = "confidence_score")
    private Double confidenceScore;

    @Column(name = "generated_at", nullable = false)
    private LocalDateTime generatedAt;

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    @Column(name = "is_archived")
    @Builder.Default
    private Boolean isArchived = false;

    @Column(name = "disclaimer", columnDefinition = "TEXT")
    private String disclaimer;

    public enum InsightType {
        MARKET_SNAPSHOT,
        PORTFOLIO_ANALYSIS,
        TRADE_IDEA,
        RISK_ASSESSMENT,
        DIVERSIFICATION_SUGGESTION,
        REBALANCE_RECOMMENDATION,
        EDUCATIONAL_CONTENT
    }

    public enum RiskLevel {
        LOW, MEDIUM, HIGH
    }

    @PrePersist
    protected void onCreate() {
        super.onCreate();
        if (generatedAt == null) {
            generatedAt = LocalDateTime.now();
        }
        if (disclaimer == null) {
            disclaimer = "Educational content only. Not financial advice. Always do your own research before making investment decisions.";
        }
    }
}