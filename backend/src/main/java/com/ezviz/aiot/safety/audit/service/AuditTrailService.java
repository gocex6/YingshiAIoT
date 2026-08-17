package com.ezviz.aiot.safety.audit.service;

import com.ezviz.aiot.safety.audit.entity.AuditLogEntity;
import com.ezviz.aiot.safety.audit.entity.OperationLogEntity;
import com.ezviz.aiot.safety.audit.repository.AuditLogRepository;
import com.ezviz.aiot.safety.audit.repository.OperationLogRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AuditTrailService {

    private final AuditLogRepository auditLogRepository;
    private final OperationLogRepository operationLogRepository;

    public AuditTrailService(AuditLogRepository auditLogRepository, OperationLogRepository operationLogRepository) {
        this.auditLogRepository = auditLogRepository;
        this.operationLogRepository = operationLogRepository;
    }

    public void record(Long projectId, Long operatorUserId, String moduleName, String operationType, String operationDesc, String requestPayload, String resultStatus) {
        LocalDateTime now = LocalDateTime.now();
        AuditLogEntity auditLog = new AuditLogEntity();
        auditLog.setProjectId(projectId);
        auditLog.setOperatorUserId(operatorUserId);
        auditLog.setModuleName(moduleName);
        auditLog.setOperationType(operationType);
        auditLog.setOperationDesc(operationDesc);
        auditLog.setRequestPayload(requestPayload);
        auditLog.setResultStatus(resultStatus == null ? "SUCCESS" : resultStatus);
        auditLog.setAuditedAt(now);
        auditLogRepository.save(auditLog);

        OperationLogEntity operationLog = new OperationLogEntity();
        operationLog.setProjectId(projectId);
        operationLog.setOperatorUserId(operatorUserId);
        operationLog.setModuleName(moduleName);
        operationLog.setOperationType(operationType);
        operationLog.setOperationDesc(operationDesc);
        operationLog.setRequestIp("SYSTEM");
        operationLog.setResultStatus(resultStatus == null ? "SUCCESS" : resultStatus);
        operationLog.setOperatedAt(now);
        operationLogRepository.save(operationLog);
    }
}
