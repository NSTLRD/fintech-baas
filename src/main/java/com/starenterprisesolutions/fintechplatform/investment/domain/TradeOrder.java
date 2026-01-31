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
@Table(name = "trade_orders", schema = "investment_schema",
       indexes = {
           @Index(name = "idx_order_account", columnList = "investment_account_id"),
           @Index(name = "idx_order_status", columnList = "status"),
           @Index(name = "idx_order_created", columnList = "created_at")
       })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TradeOrder extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID id;
    
    @Column(name = "investment_account_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID investmentAccountId;
    
    @Column(name = "alpaca_order_id", nullable = false)
    private String alpacaOrderId;
    
    @Column(nullable = false)
    private String symbol;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderSide side;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderType type;
    
    @Column(nullable = false, precision = 19, scale = 6)
    private BigDecimal quantity;
    
    @Column(name = "limit_price", precision = 19, scale = 2)
    private BigDecimal limitPrice;
    
    @Column(name = "filled_price", precision = 19, scale = 2)
    private BigDecimal filledPrice;
    
    @Column(name = "filled_quantity", precision = 19, scale = 6)
    private BigDecimal filledQuantity;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status;
    
    @Column(name = "submitted_at")
    private LocalDateTime submittedAt;
    
    @Column(name = "filled_at")
    private LocalDateTime filledAt;
    
    @Column(name = "failure_reason", columnDefinition = "TEXT")
    private String failureReason;
}