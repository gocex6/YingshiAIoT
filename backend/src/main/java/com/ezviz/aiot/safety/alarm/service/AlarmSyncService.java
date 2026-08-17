package com.ezviz.aiot.safety.alarm.service;

import com.ezviz.aiot.safety.alarm.dto.AlarmSyncResponse;
import com.ezviz.aiot.safety.common.BusinessException;
import com.ezviz.aiot.safety.device.client.EzvizApiException;
import com.ezviz.aiot.safety.alarm.client.EzvizAlarmClient;
import com.ezviz.aiot.safety.security.CurrentUser;
import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class AlarmSyncService {

    private static final Logger log = LoggerFactory.getLogger(AlarmSyncService.class);
    private static final int PAGE_SIZE = 50;
    private static final DateTimeFormatter EZVIZ_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final EzvizAlarmClient alarmClient;
    private final AlarmIngestService ingestService;
    private final CurrentUser currentUser;

    public AlarmSyncService(EzvizAlarmClient alarmClient, AlarmIngestService ingestService, CurrentUser currentUser) {
        this.alarmClient = alarmClient;
        this.ingestService = ingestService;
        this.currentUser = currentUser;
    }

    @Transactional
    public AlarmSyncResponse sync(Long projectId, LocalDateTime startTime, LocalDateTime endTime) {
        Long normalizedProjectId = projectId != null ? projectId : currentUser.projectIdOrNull();
        if (normalizedProjectId == null) throw new BusinessException("MISSING_PROJECT_ID", "无法确定项目ID", HttpStatus.BAD_REQUEST);
        int processed = 0;
        int duplicates = 0;
        int unmatched = 0;
        int failed = 0;
        int pageStart = 0;

        log.info("Starting Ezviz alarm sync, projectId={}", normalizedProjectId);
        try {
            while (true) {
                var payloads = alarmClient.listAlarms(
                        pageStart,
                        PAGE_SIZE,
                        startTime == null ? null : startTime.format(EZVIZ_TIME_FORMATTER),
                        endTime == null ? null : endTime.format(EZVIZ_TIME_FORMATTER)
                );
                if (payloads.isEmpty()) {
                    break;
                }
                for (JsonNode payload : payloads) {
                    try {
                        var result = ingestService.ingest(payload, "SYNC", normalizedProjectId);
                        if ("PROCESSED".equals(result.status())) {
                            processed++;
                        } else if ("DUPLICATE".equals(result.status())) {
                            duplicates++;
                        } else if ("UNMATCHED".equals(result.status())) {
                            unmatched++;
                        }
                    } catch (RuntimeException exception) {
                        failed++;
                        log.warn("Failed to process Ezviz alarm payload during sync", exception);
                    }
                }
                if (payloads.size() < PAGE_SIZE) {
                    break;
                }
                pageStart += PAGE_SIZE;
            }
            log.info("Finished Ezviz alarm sync, projectId={}, processed={}, duplicates={}, unmatched={}, failed={}", normalizedProjectId, processed, duplicates, unmatched, failed);
            return new AlarmSyncResponse(processed, duplicates, unmatched, failed, "Alarm sync finished");
        } catch (EzvizApiException exception) {
            log.error("Ezviz alarm sync failed, projectId={}", normalizedProjectId, exception);
            if (exception.getMessage() != null && exception.getMessage().contains("EZVIZ_ACCESS_TOKEN")) {
                throw new BusinessException("EZVIZ_CONFIG_MISSING", "EZVIZ_ACCESS_TOKEN is not configured", HttpStatus.INTERNAL_SERVER_ERROR);
            }
            throw new BusinessException("EZVIZ_ALARM_SYNC_FAILED", exception.getMessage(), HttpStatus.BAD_GATEWAY);
        }
    }
}
