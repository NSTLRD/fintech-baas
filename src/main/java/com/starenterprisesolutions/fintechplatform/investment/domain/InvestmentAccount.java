package com.starenterprisesolutions.fintechplatform.investment.domain;

import com.starenterprisesolutions.fintechplatform.shared.audit.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "investment_accounts", schema = "investment_schema",
       indexes = @Index(name = "idx_investment_user", columnList = "user_id"))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InvestmentAccount extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID id;
    
    @Column(name = "user_id", nullable = false, unique = true)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID userId;

    @Column(name = "alpaca_account_id", nullable = false, unique = true)
    private String alpacaAccountId;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccountStatus status;
    
    @Column(name = "approved_at")
    private LocalDateTime approvedAt;
    
    @Column(name = "closed_at")
    private LocalDateTime closedAt;
}