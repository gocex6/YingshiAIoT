package com.ezviz.aiot.safety.audit.dto;

import com.ezviz.aiot.safety.audit.repository.AuditLogProjection;

import java.time.LocalDateTime;

public record AuditLogResponse(
        Long id,
        Long projectId,
        String moduleName,
        String operationType,
        String operationDesc,
        Long operatorUserId,
        String operatorName,
        String resultStatus,
        LocalDateTime auditedAt
) {
    public static AuditLogResponse from(AuditLogProjection log) {
        return new AuditLogResponse(
                log.getId(),
                log.getProjectId(),
                log.getModuleName(),
                log.getOperationType(),
                log.getOperationDesc(),
                log.getOperatorUserId(),
                log.getOperatorName(),
                log.getResultStatus(),
                log.getAuditedAt()
        );
    }
}
