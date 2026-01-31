package com.starenterprisesolutions.fintechplatform.advisor.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface InsightRepository extends JpaRepository<Insight, UUID> {
    
    Page<Insight> findByUserIdAndIsArchivedOrderByGeneratedAtDesc(UUID userId, Boolean isArchived, Pageable pageable);
    
    List<Insight> findByUserIdAndSymbolAndIsArchivedOrderByGeneratedAtDesc(UUID userId, String symbol, Boolean isArchived);
    
    List<Insight> findByUserIdAndInsightTypeAndIsArchivedOrderByGeneratedAtDesc(UUID userId, Insight.InsightType insightType, Boolean isArchived);
    
    @Query("SELECT i FROM Insight i WHERE i.userId = :userId AND i.expiresAt IS NOT NULL AND i.expiresAt < :currentTime AND i.isArchived = false")
    List<Insight> findExpiredInsights(@Param("userId") UUID userId, @Param("currentTime") LocalDateTime currentTime);
    
    @Query("SELECT i FROM Insight i WHERE i.symbol = :symbol AND i.insightType = :insightType AND i.generatedAt >= :since AND i.isArchived = false")
    List<Insight> findRecentInsightsBySymbolAndType(@Param("symbol") String symbol, 
                                                   @Param("insightType") Insight.InsightType insightType,
                                                   @Param("since") LocalDateTime since);
    
    @Query("SELECT COUNT(i) FROM Insight i WHERE i.userId = :userId AND i.generatedAt >= :startDate")
    long countUserInsightsByDateRange(@Param("userId") UUID userId, @Param("startDate") LocalDateTime startDate);
}