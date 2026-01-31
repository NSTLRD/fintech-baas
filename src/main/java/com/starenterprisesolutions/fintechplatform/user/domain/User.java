package com.starenterprisesolutions.fintechplatform.user.domain;

import com.starenterprisesolutions.fintechplatform.shared.audit.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "users", schema = "user_schema")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User extends AuditableEntity {

    @Id
    @JdbcTypeCode(SqlTypes.UUID)
    private UUID id; // Will be set from Keycloak ID

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false, unique = true, name = "keycloak_id")
    private String keycloakId;

    @Column(name = "first_name")
    private String firstName;

    @Column(name = "last_name")
    private String lastName;

    @Column(nullable = false)
    private String country;

    private String ssn; // encrypted, for US users

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, name = "kyc_status")
    private KycStatus kycStatus = KycStatus.NOT_STARTED;

    @Column(nullable = false)
    private Boolean active = true;

    @Column(name = "kyc_completed_at")
    private LocalDateTime kycCompletedAt;
}
