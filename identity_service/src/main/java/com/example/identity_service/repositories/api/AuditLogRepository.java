package com.example.identity_service.repositories.api;

import com.example.identity_service.entities.api.AuditLogEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLogEntity, String> {
        @Query(
                value = """
                        SELECT *
                        FROM audit_log a
                        WHERE (:from IS NULL OR a.occurred_at >= :from)
                          AND (:to IS NULL OR a.occurred_at <= :to)
                          AND (:username IS NULL OR a.username LIKE %:username%)
                          AND (:path IS NULL or a.path LIKE %:path%)
                          AND (:status IS NULL OR a.status = :status)
                        ORDER BY a.occurred_at DESC
                        """,
                countQuery = """
                        SELECT COUNT(*)
                        FROM audit_log a
                        WHERE (:from IS NULL OR a.occurred_at >= :from)
                          AND (:to IS NULL OR a.occurred_at <= :to)
                          AND (:username IS NULL OR a.username LIKE %:username%)
                          AND (:path IS NULL or a.path LIKE %:path%)
                          AND (:status IS NULL OR a.status = :status)
                        """,
                nativeQuery = true
        )
    Page<AuditLogEntity> search(
                @Param("from")LocalDateTime from,
                @Param("to") LocalDateTime to,
                @Param("username")String username,
                @Param("path")String path,
                @Param("status")Integer status,
                Pageable pageable
                );

}
