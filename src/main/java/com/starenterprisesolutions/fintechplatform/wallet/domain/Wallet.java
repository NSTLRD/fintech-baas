package com.starenterprisesolutions.fintechplatform.wallet.domain;

import com.starenterprisesolutions.fintechplatform.shared.audit.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "wallets", schema = "wallet_schema", indexes = @Index(name = "idx_wallet_user", columnList = "user_id"))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Wallet extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID userId;

    @Column(name = "tatum_account_id", nullable = false, unique = true)
    private String tatumAccountId;

    @Column(name = "address")
    private String address;

    @Column(nullable = false)
    @Builder.Default
    private String currency = "USDC";

    @Column(nullable = false, precision = 19, scale = 6)
    @Builder.Default
    private BigDecimal balance = BigDecimal.ZERO;

    @Column(nullable = false)
    @Builder.Default
    private Boolean active = true;

    @Version
    private Long version; // for optimistic locking
}