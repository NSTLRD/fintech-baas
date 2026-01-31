package com.starenterprisesolutions.fintechplatform.remittance.domain;

import com.starenterprisesolutions.fintechplatform.shared.audit.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "remittances", schema = "remittance_schema", indexes = {
        @Index(name = "idx_remittance_user", columnList = "user_id"),
        @Index(name = "idx_remittance_status", columnList = "status"),
        @Index(name = "idx_remittance_created", columnList = "created_at")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Remittance extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID userId;

    @Column(name = "beneficiary_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID beneficiaryId;

    @Column(name = "felix_transaction_id", nullable = false)
    private String felixTransactionId;

    @Column(name = "source_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal sourceAmount;

    @Column(name = "source_currency", nullable = false)
    private String sourceCurrency;

    @Column(name = "destination_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal destinationAmount;

    @Column(name = "destination_currency", nullable = false)
    private String destinationCurrency;

    @Column(name = "exchange_rate", nullable = false, precision = 19, scale = 6)
    private BigDecimal exchangeRate;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal fee;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RemittanceStatus status;

    @Column(name = "status_details", columnDefinition = "TEXT")
    private String statusDetails;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "failure_reason", columnDefinition = "TEXT")
    private String failureReason;
}