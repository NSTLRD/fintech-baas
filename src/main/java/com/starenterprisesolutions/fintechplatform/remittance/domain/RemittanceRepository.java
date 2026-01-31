package com.starenterprisesolutions.fintechplatform.remittance.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RemittanceRepository extends JpaRepository<Remittance, UUID> {

    List<Remittance> findByUserId(UUID userId);

    Optional<Remittance> findByFelixTransactionId(String felixTransactionId);

    Page<Remittance> findByUserIdOrderByCreatedAtDesc(UUID userId, Pageable pageable);

    List<Remittance> findByUserIdAndStatus(UUID userId, RemittanceStatus status);
}