package com.ezviz.aiot.safety.alarm.service;

import com.ezviz.aiot.safety.alarm.dto.AlarmDetailResponse;
import com.ezviz.aiot.safety.alarm.dto.AlarmEvidenceResponse;
import com.ezviz.aiot.safety.alarm.dto.AlarmPageResponse;
import com.ezviz.aiot.safety.alarm.dto.AlarmSummaryResponse;
import com.ezviz.aiot.safety.alarm.dto.DisposalLogResponse;
import com.ezviz.aiot.safety.alarm.entity.EventClipEntity;
import com.ezviz.aiot.safety.alarm.repository.AlarmDetailProjection;
import com.ezviz.aiot.safety.alarm.repository.AlarmEntityRepository;
import com.ezviz.aiot.safety.alarm.repository.EventClipRepository;
import com.ezviz.aiot.safety.common.BusinessException;
import com.ezviz.aiot.safety.security.CurrentUser;
import com.ezviz.aiot.safety.video.client.EzvizMediaClient;
import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Map;

@Service
public class AlarmQueryService {

    private static final Logger log = LoggerFactory.getLogger(AlarmQueryService.class);
    private static final DateTimeFormatter API_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final int EVENT_PLAYBACK_BEFORE_SECONDS = 10;
    private static final int EVENT_PLAYBACK_AFTER_SECONDS = 20;

    private final AlarmEntityRepository alarmRepository;
    private final CurrentUser currentUser;
    private final EventClipRepository eventClipRepository;
    private final EzvizMediaClient mediaClient;

    public AlarmQueryService(AlarmEntityRepository alarmRepository, CurrentUser currentUser, EventClipRepository eventClipRepository, EzvizMediaClient mediaClient) {
        this.alarmRepository = alarmRepository;
        this.currentUser = currentUser;
        this.eventClipRepository = eventClipRepository;
        this.mediaClient = mediaClient;
    }

    @Transactional(readOnly = true)
    public AlarmPageResponse listAlarms(Long projectId, String status, Long deviceId, String startTime, String endTime, int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 100);
        LocalDateTime parsedStart = parseTime(startTime);
        LocalDateTime parsedEnd = parseTime(endTime);
        String normalizedStatus = blankToNull(status);
        Long normalizedProjectId = projectId != null ? projectId : currentUser.projectIdOrNull();
        if (normalizedProjectId == null) throw new BusinessException("MISSING_PROJECT_ID", "无法确定项目ID", HttpStatus.BAD_REQUEST);

        var items = alarmRepository.findAlarmPage(
                normalizedProjectId,
                normalizedStatus,
                deviceId,
                parsedStart,
                parsedEnd,
                safeSize,
                safePage * safeSize
        ).stream().map(item -> new AlarmSummaryResponse(
                item.getId(),
                item.getAlarmNo(),
                item.getOccurredAt(),
                item.getDeviceId(),
                item.getDeviceName(),
                item.getDeviceSerial(),
                item.getLocation(),
                item.getAreaName(),
                item.getAlarmType(),
                item.getAlarmLevel(),
                item.getAlarmStatus()
        )).toList();

        long total = alarmRepository.countAlarms(normalizedProjectId, normalizedStatus, deviceId, parsedStart, parsedEnd);
        return new AlarmPageResponse(items, safePage, safeSize, total);
    }

    @Transactional(readOnly = true)
    public AlarmDetailResponse getAlarmDetail(Long id) {
        AlarmDetailProjection detail = alarmRepository.findAlarmDetail(id)
                .orElseThrow(() -> new BusinessException("ALARM_NOT_FOUND", "Alarm not found", HttpStatus.NOT_FOUND));

        var evidences = alarmRepository.findEvidences(id).stream()
                .map(evidence -> new AlarmEvidenceResponse(
                        evidence.getId(),
                        evidence.getEvidenceType(),
                        evidence.getEvidenceUrl(),
                        evidence.getThumbnailUrl(),
                        evidence.getBboxJson(),
                        evidence.getSource()
                ))
                .toList();
        var logs = alarmRepository.findDisposalLogs(id).stream()
                .map(log -> new DisposalLogResponse(
                        log.getId(),
                        log.getActionType(),
                        log.getActionNote(),
                        log.getAttachmentJson(),
                        log.getOperatedAt(),
                        log.getOperatorName()
                ))
                .toList();

        return new AlarmDetailResponse(
                detail.getId(),
                detail.getAlarmNo(),
                detail.getAlarmTitle(),
                detail.getAlarmType(),
                detail.getAlarmLevel(),
                detail.getAlarmStatus(),
                detail.getOccurredAt(),
                detail.getDeviceId(),
                detail.getDeviceName(),
                detail.getDeviceSerial(),
                detail.getPointId(),
                detail.getPointName(),
                detail.getLocation(),
                detail.getAreaName(),
                detail.getConfidence(),
                detail.getRawPayload(),
                evidences,
                logs
        );
    }

    private LocalDateTime parseTime(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return LocalDateTime.parse(value, API_TIME_FORMATTER);
        } catch (DateTimeParseException ignored) {
            try {
                return LocalDateTime.parse(value);
            } catch (DateTimeParseException exception) {
                throw new BusinessException("INVALID_TIME", "Time must use yyyy-MM-dd HH:mm:ss or ISO datetime", HttpStatus.BAD_REQUEST);
            }
        }
    }

    @Transactional
    public Object getEventPlayback(Long alarmId) {
        AlarmDetailProjection detail = alarmRepository.findAlarmDetail(alarmId)
                .orElseThrow(() -> new BusinessException("ALARM_NOT_FOUND", "Alarm not found", HttpStatus.NOT_FOUND));

        var clips = eventClipRepository.findByAlarmIdOrderByStartedAtAsc(alarmId);
        if (!clips.isEmpty()) {
            EventClipEntity clip = clips.get(0);
            // Check if cached clip is still valid
            if (clip.getExpiresAt() == null || clip.getExpiresAt().isAfter(LocalDateTime.now())) {
                return Map.of(
                        "sourceType", clip.getSourceType(),
                        "url", clip.getClipUrl() != null ? clip.getClipUrl() : "",
                        "startTime", clip.getStartedAt().toString(),
                        "endTime", clip.getEndedAt().toString(),
                        "cached", clip.getCached(),
                        "expiresAt", clip.getExpiresAt() != null ? clip.getExpiresAt().toString() : null
                );
            }
        }

        LocalDateTime occurredAt = detail.getOccurredAt();
        if (occurredAt == null) {
            return Map.of("sourceType", "", "url", "", "startTime", "", "endTime", "", "cached", false, "expiresAt", null, "message", "Alarm has no timestamp");
        }

        String deviceSerial = detail.getDeviceSerial();
        Integer channelNo = detail.getPointId() != null ? 1 : 1;
        LocalDateTime startTime = occurredAt.minusSeconds(EVENT_PLAYBACK_BEFORE_SECONDS);
        LocalDateTime endTime = occurredAt.plusSeconds(EVENT_PLAYBACK_AFTER_SECONDS);
        LocalDateTime expiresAt = LocalDateTime.now().plusHours(2);

        try {
            JsonNode cloudRecords = mediaClient.queryCloudRecords(
                    deviceSerial, channelNo,
                    startTime.format(API_TIME_FORMATTER),
                    endTime.format(API_TIME_FORMATTER)
            );
            if (cloudRecords != null && cloudRecords.isArray() && !cloudRecords.isEmpty()) {
                String url = mediaClient.getPlaybackAddress(deviceSerial, channelNo,
                        startTime.format(API_TIME_FORMATTER),
                        endTime.format(API_TIME_FORMATTER),
                        1, null).url();
                saveEventClip(alarmId, deviceSerial, channelNo, "CLOUD", url, startTime, endTime, expiresAt);
                return Map.of("sourceType", "CLOUD", "url", url,
                        "startTime", startTime.toString(), "endTime", endTime.toString(),
                        "cached", true, "expiresAt", expiresAt.toString());
            }
        } catch (Exception e) {
            log.debug("Cloud records not available for alarm {}, deviceSerial={}", alarmId, deviceSerial, e);
        }

        try {
            JsonNode localRecords = mediaClient.queryLocalRecords(
                    deviceSerial, channelNo,
                    startTime.format(API_TIME_FORMATTER),
                    endTime.format(API_TIME_FORMATTER)
            );
            if (localRecords != null && !localRecords.isMissingNode()) {
                String url = mediaClient.getPlaybackAddress(deviceSerial, channelNo,
                        startTime.format(API_TIME_FORMATTER),
                        endTime.format(API_TIME_FORMATTER),
                        1, null).url();
                saveEventClip(alarmId, deviceSerial, channelNo, "LOCAL", url, startTime, endTime, expiresAt);
                return Map.of("sourceType", "LOCAL", "url", url,
                        "startTime", startTime.toString(), "endTime", endTime.toString(),
                        "cached", true, "expiresAt", expiresAt.toString());
            }
        } catch (Exception e) {
            log.debug("Local records not available for alarm {}, deviceSerial={}", alarmId, deviceSerial, e);
        }

        return Map.of("sourceType", "", "url", "", "startTime", startTime.toString(), "endTime", endTime.toString(),
                "cached", false, "expiresAt", null, "message", "No recording available for this time window");
    }

    private void saveEventClip(Long alarmId, String deviceSerial, Integer channelNo, String sourceType,
                                String url, LocalDateTime startTime, LocalDateTime endTime, LocalDateTime expiresAt) {
        EventClipEntity clip = new EventClipEntity();
        clip.setAlarmId(alarmId);
        clip.setDeviceSerial(deviceSerial);
        clip.setChannelNo(channelNo != null ? channelNo : 1);
        clip.setSourceType(sourceType);
        clip.setClipUrl(url);
        clip.setStartedAt(startTime);
        clip.setEndedAt(endTime);
        clip.setCached(true);
        clip.setExpiresAt(expiresAt);
        eventClipRepository.save(clip);
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
