package com.ezviz.aiot.safety.audit.repository;

import java.time.LocalDateTime;

public interface AuditLogProjection {
    Long getId();

    Long getProjectId();

    String getModuleName();

    String getOperationType();

    String getOperationDesc();

    Long getOperatorUserId();

    String getOperatorName();

    String getResultStatus();

    LocalDateTime getAuditedAt();
}
