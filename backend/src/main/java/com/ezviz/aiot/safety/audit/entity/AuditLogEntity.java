package com.ezviz.aiot.safety.audit.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "audit_logs")
public class AuditLogEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "project_id")
    private Long projectId;

    @Column(name = "module_name", nullable = false, length = 80)
    private String moduleName;

    @Column(name = "operation_type", nullable = false, length = 60)
    private String operationType;

    @Column(name = "operation_desc", nullable = false, length = 500)
    private String operationDesc;

    @Column(name = "operator_user_id")
    private Long operatorUserId;

    @Column(name = "request_payload", columnDefinition = "json")
    private String requestPayload;

    @Column(name = "result_status", nullable = false, length = 24)
    private String resultStatus = "SUCCESS";

    @Column(name = "audited_at", nullable = false)
    private LocalDateTime auditedAt;

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public void setModuleName(String moduleName) {
        this.moduleName = moduleName;
    }

    public void setOperationType(String operationType) {
        this.operationType = operationType;
    }

    public void setOperationDesc(String operationDesc) {
        this.operationDesc = operationDesc;
    }

    public void setOperatorUserId(Long operatorUserId) {
        this.operatorUserId = operatorUserId;
    }

    public void setRequestPayload(String requestPayload) {
        this.requestPayload = requestPayload;
    }

    public void setResultStatus(String resultStatus) {
        this.resultStatus = resultStatus;
    }

    public void setAuditedAt(LocalDateTime auditedAt) {
        this.auditedAt = auditedAt;
    }
}
