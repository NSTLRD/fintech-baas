package com.starenterprisesolutions.fintechplatform.wallet.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface WalletRepository extends JpaRepository<Wallet, UUID> {

    Optional<Wallet> findByUserIdAndActive(UUID userId, Boolean active);

    Optional<Wallet> findByTatumAccountId(String tatumAccountId);

    List<Wallet> findByUserId(UUID userId);

    boolean existsByUserId(UUID userId);

    @Query("SELECT w FROM Wallet w WHERE w.userId = :userId AND w.active = true")
    Optional<Wallet> findActiveWalletByUserId(@Param("userId") UUID userId);

    Optional<Wallet> findByAddress(String address);
}