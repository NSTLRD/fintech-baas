package com.starenterprisesolutions.fintechplatform.wallet.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface WalletTransactionRepository extends JpaRepository<WalletTransaction, UUID> {
    
    Page<WalletTransaction> findByWalletIdOrderByCreatedAtDesc(UUID walletId, Pageable pageable);
    
    List<WalletTransaction> findByWalletIdAndStatusOrderByCreatedAtDesc(UUID walletId, TransactionStatus status);
    
    Optional<WalletTransaction> findByTxHash(String txHash);
    
    @Query("SELECT t FROM WalletTransaction t WHERE t.walletId = :walletId AND t.createdAt >= :fromDate ORDER BY t.createdAt DESC")
    List<WalletTransaction> findRecentTransactions(@Param("walletId") UUID walletId, 
                                                  @Param("fromDate") LocalDateTime fromDate);
    
    @Query("SELECT t FROM WalletTransaction t WHERE t.walletId = :walletId AND t.type = :type ORDER BY t.createdAt DESC")
    List<WalletTransaction> findByWalletIdAndType(@Param("walletId") UUID walletId, 
                                                 @Param("type") TransactionType type);
}