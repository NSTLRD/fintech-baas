package com.starenterprisesolutions.fintechplatform.remittance.domain;

import com.starenterprisesolutions.fintechplatform.shared.audit.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.UUID;

@Entity
@Table(name = "beneficiaries", schema = "remittance_schema", indexes = @Index(name = "idx_beneficiary_user", columnList = "user_id"))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Beneficiary extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID userId;

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    @Column(nullable = false)
    private String country;

    @Enumerated(EnumType.STRING)
    @Column(name = "payout_method", nullable = false)
    private PayoutMethod payoutMethod;

    @Column(name = "account_details", columnDefinition = "TEXT", nullable = false)
    private String accountDetails; // JSON: bank account, mobile wallet, etc.

    @Column(nullable = false)
    @Builder.Default
    private Boolean active = true;
}