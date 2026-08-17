package com.ezviz.aiot.safety.audit.repository;

import com.ezviz.aiot.safety.audit.entity.AuditLogEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface AuditLogRepository extends JpaRepository<AuditLogEntity, Long> {

    @Query(value = """
            SELECT l.id AS id,
                   l.project_id AS projectId,
                   l.module_name AS moduleName,
                   l.operation_type AS operationType,
                   l.operation_desc AS operationDesc,
                   l.operator_user_id AS operatorUserId,
                   u.display_name AS operatorName,
                   l.result_status AS resultStatus,
                   l.audited_at AS auditedAt
            FROM audit_logs l
            LEFT JOIN sys_user u ON u.id = l.operator_user_id
            WHERE (:projectId IS NULL OR l.project_id = :projectId)
              AND (:moduleName IS NULL OR l.module_name = :moduleName)
              AND (:operatorUserId IS NULL OR l.operator_user_id = :operatorUserId)
              AND (:resultStatus IS NULL OR l.result_status = :resultStatus)
              AND (:startTime IS NULL OR l.audited_at >= :startTime)
              AND (:endTime IS NULL OR l.audited_at <= :endTime)
            ORDER BY l.audited_at DESC
            """, nativeQuery = true)
    List<AuditLogProjection> findRecentLogs(@Param("projectId") Long projectId,
                                            @Param("moduleName") String moduleName,
                                            @Param("operatorUserId") Long operatorUserId,
                                            @Param("resultStatus") String resultStatus,
                                            @Param("startTime") LocalDateTime startTime,
                                            @Param("endTime") LocalDateTime endTime,
                                            Pageable pageable);
}
