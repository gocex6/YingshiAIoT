package com.ezviz.aiot.safety.audit.controller;

import com.ezviz.aiot.safety.audit.dto.AuditLogResponse;
import com.ezviz.aiot.safety.audit.service.AuditLogQueryService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/audit-logs")
public class AuditLogController {
    private final AuditLogQueryService auditLogQueryService;

    public AuditLogController(AuditLogQueryService auditLogQueryService) {
        this.auditLogQueryService = auditLogQueryService;
    }

    @GetMapping
    public List<AuditLogResponse> findRecent(@RequestParam(required = false) Long projectId,
                                             @RequestParam(required = false) String moduleName,
                                             @RequestParam(required = false) Long operatorUserId,
                                             @RequestParam(required = false) String resultStatus,
                                             @RequestParam(required = false)
                                             @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
                                             @RequestParam(required = false)
                                             @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime,
                                             @RequestParam(defaultValue = "50") int size) {
        return auditLogQueryService.findRecent(projectId, moduleName, operatorUserId, resultStatus, startTime, endTime, size);
    }
}
