package com.starenterprisesolutions.fintechplatform.investment.domain;

import com.starenterprisesolutions.fintechplatform.shared.audit.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "positions", schema = "investment_schema",
       uniqueConstraints = @UniqueConstraint(
           name = "uk_position_account_symbol",
           columnNames = {"investment_account_id", "symbol"}
       ))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Position extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID id;
    
    @Column(name = "investment_account_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID investmentAccountId;
    
    @Column(nullable = false)
    private String symbol;
    
    @Column(nullable = false, precision = 19, scale = 6)
    private BigDecimal quantity;
    
    @Column(name = "average_price", nullable = false, precision = 19, scale = 2)
    private BigDecimal averagePrice;
    
    @Column(name = "current_price", precision = 19, scale = 2)
    private BigDecimal currentPrice;
    
    @Column(name = "market_value", precision = 19, scale = 2)
    private BigDecimal marketValue;
    
    @Column(name = "last_synced_at")
    private LocalDateTime lastSyncedAt;
}