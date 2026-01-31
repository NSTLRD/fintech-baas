package com.starenterprisesolutions.fintechplatform.shared.audit;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, String> {
    
    List<AuditLog> findByEntityTypeAndEntityIdOrderByCreatedAtDesc(String entityType, String entityId);
    
    List<AuditLog> findByUserIdOrderByCreatedAtDesc(String userId);
    
    @Query("SELECT a FROM AuditLog a WHERE a.entityType = :entityType AND a.createdAt >= :fromDate ORDER BY a.createdAt DESC")
    List<AuditLog> findByEntityTypeAndCreatedAtAfter(@Param("entityType") String entityType, 
                                                    @Param("fromDate") LocalDateTime fromDate);
}