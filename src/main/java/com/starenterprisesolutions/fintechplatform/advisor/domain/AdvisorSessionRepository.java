package com.starenterprisesolutions.fintechplatform.advisor.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AdvisorSessionRepository extends JpaRepository<AdvisorSession, UUID> {
    
    List<AdvisorSession> findByUserIdOrderByStartedAtDesc(UUID userId);
    
    List<AdvisorSession> findByUserIdAndStatusOrderByStartedAtDesc(UUID userId, AdvisorSession.SessionStatus status);
    
    Optional<AdvisorSession> findBySessionIdAndUserId(UUID sessionId, UUID userId);
    
    @Query("SELECT s FROM AdvisorSession s WHERE s.status = :status AND s.startedAt < :expiredBefore")
    List<AdvisorSession> findExpiredSessions(@Param("status") AdvisorSession.SessionStatus status, 
                                            @Param("expiredBefore") LocalDateTime expiredBefore);
    
    @Query("SELECT COUNT(s) FROM AdvisorSession s WHERE s.userId = :userId AND s.sessionType = :sessionType AND s.startedAt >= :startDate")
    long countUserSessionsByTypeAndDateRange(@Param("userId") UUID userId, 
                                           @Param("sessionType") AdvisorSession.SessionType sessionType,
                                           @Param("startDate") LocalDateTime startDate);
}