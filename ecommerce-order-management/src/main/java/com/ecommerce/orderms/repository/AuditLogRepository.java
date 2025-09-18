package com.ecommerce.orderms.repository;

import com.ecommerce.orderms.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    List<AuditLog> findByComponent(String component);

    List<AuditLog> findByAction(String action);

    List<AuditLog> findByEventTimeBetween(LocalDateTime startTime, LocalDateTime endTime);

    @Query("SELECT a FROM AuditLog a WHERE a.component = :component AND a.action = :action")
    List<AuditLog> findByComponentAndAction(@Param("component") String component, 
                                           @Param("action") String action);

    @Query("SELECT a FROM AuditLog a WHERE a.eventTime >= :since ORDER BY a.eventTime DESC")
    List<AuditLog> findRecentLogs(@Param("since") LocalDateTime since);

    @Query("SELECT a FROM AuditLog a WHERE a.details LIKE %:keyword%")
    List<AuditLog> searchByDetailsKeyword(@Param("keyword") String keyword);

    @Query("SELECT COUNT(a) FROM AuditLog a WHERE a.component = :component")
    long countByComponent(@Param("component") String component);

    @Query("SELECT a.component, COUNT(a) FROM AuditLog a GROUP BY a.component")
    List<Object[]> getComponentStatistics();

    @Query("SELECT a FROM AuditLog a ORDER BY a.eventTime DESC")
    List<AuditLog> findAllOrderByEventTimeDesc();
}