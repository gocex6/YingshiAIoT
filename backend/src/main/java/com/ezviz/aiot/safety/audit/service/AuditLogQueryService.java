package com.ezviz.aiot.safety.audit.service;

import com.ezviz.aiot.safety.audit.dto.AuditLogResponse;
import com.ezviz.aiot.safety.audit.repository.AuditLogRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AuditLogQueryService {
    private final AuditLogRepository auditLogRepository;

    public AuditLogQueryService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    public List<AuditLogResponse> findRecent(Long projectId,
                                             String moduleName,
                                             Long operatorUserId,
                                             String resultStatus,
                                             LocalDateTime startTime,
                                             LocalDateTime endTime,
                                             int size) {
        int safeSize = Math.max(1, Math.min(size, 100));
        return auditLogRepository.findRecentLogs(projectId, blankToNull(moduleName), operatorUserId, blankToNull(resultStatus), startTime, endTime, PageRequest.of(0, safeSize))
                .stream()
                .map(AuditLogResponse::from)
                .toList();
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
