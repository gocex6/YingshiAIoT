package com.ezviz.aiot.safety.alarm.service;

import com.ezviz.aiot.safety.alarm.dto.AlarmWebhookResponse;
import com.ezviz.aiot.safety.alarm.entity.AiEventEntity;
import com.ezviz.aiot.safety.alarm.entity.AlarmEntity;
import com.ezviz.aiot.safety.alarm.entity.AlarmEventEntity;
import com.ezviz.aiot.safety.alarm.entity.AlarmRawEntity;
import com.ezviz.aiot.safety.alarm.entity.DisposalLogEntity;
import com.ezviz.aiot.safety.alarm.entity.DisposalTaskEntity;
import com.ezviz.aiot.safety.alarm.entity.EventEvidenceEntity;
import com.ezviz.aiot.safety.alarm.repository.AiEventRepository;
import com.ezviz.aiot.safety.alarm.repository.AlarmEntityRepository;
import com.ezviz.aiot.safety.alarm.repository.AlarmEventRepository;
import com.ezviz.aiot.safety.alarm.repository.AlarmRawRepository;
import com.ezviz.aiot.safety.alarm.repository.AlarmRuleRepository;
import com.ezviz.aiot.safety.alarm.repository.DisposalLogRepository;
import com.ezviz.aiot.safety.alarm.repository.DisposalTaskRepository;
import com.ezviz.aiot.safety.alarm.repository.EventEvidenceRepository;
import com.ezviz.aiot.safety.device.entity.DeviceEntity;
import com.ezviz.aiot.safety.device.repository.DeviceRepository;
import com.ezviz.aiot.safety.ezviz.entity.EzvizAlarmTypeMappingEntity;
import com.ezviz.aiot.safety.ezviz.service.EzvizAlarmTypeMappingService;
import com.ezviz.aiot.safety.notification.service.NotificationService;
import com.ezviz.aiot.safety.video.entity.CameraPointEntity;
import com.ezviz.aiot.safety.video.repository.CameraPointRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.HexFormat;

@Service
public class AlarmIngestService {

    private static final Logger log = LoggerFactory.getLogger(AlarmIngestService.class);
    private static final ZoneId DEFAULT_ZONE = ZoneId.of("Asia/Shanghai");
    private static final DateTimeFormatter EZVIZ_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final ObjectMapper objectMapper;
    private final AlarmEventRepository alarmEventRepository;
    private final DeviceRepository deviceRepository;
    private final CameraPointRepository cameraPointRepository;
    private final AlarmRuleRepository alarmRuleRepository;
    private final AiEventRepository aiEventRepository;
    private final EventEvidenceRepository evidenceRepository;
    private final AlarmEntityRepository alarmRepository;
    private final DisposalTaskRepository taskRepository;
    private final DisposalLogRepository logRepository;
    private final EzvizAlarmTypeMappingService mappingService;
    private final NotificationService notificationService;
    private final AlarmRawRepository alarmRawRepository;

    public AlarmIngestService(
            ObjectMapper objectMapper,
            AlarmEventRepository alarmEventRepository,
            DeviceRepository deviceRepository,
            CameraPointRepository cameraPointRepository,
            AlarmRuleRepository alarmRuleRepository,
            AiEventRepository aiEventRepository,
            EventEvidenceRepository evidenceRepository,
            AlarmEntityRepository alarmRepository,
            DisposalTaskRepository taskRepository,
            DisposalLogRepository logRepository,
            EzvizAlarmTypeMappingService mappingService,
            NotificationService notificationService,
            AlarmRawRepository alarmRawRepository
    ) {
        this.objectMapper = objectMapper;
        this.alarmEventRepository = alarmEventRepository;
        this.deviceRepository = deviceRepository;
        this.cameraPointRepository = cameraPointRepository;
        this.alarmRuleRepository = alarmRuleRepository;
        this.aiEventRepository = aiEventRepository;
        this.evidenceRepository = evidenceRepository;
        this.alarmRepository = alarmRepository;
        this.taskRepository = taskRepository;
        this.logRepository = logRepository;
        this.mappingService = mappingService;
        this.notificationService = notificationService;
        this.alarmRawRepository = alarmRawRepository;
    }

    @Transactional
    public AlarmWebhookResponse ingest(JsonNode payload, String source, Long projectId) {
        String rawPayload = toJson(payload);
        String payloadHash = sha256(rawPayload);
        String sourceAlarmId = firstText(payload, "alarmId", "alarm_id", "msgId", "id", "alarmNo", "eventId");

        var duplicate = sourceAlarmId == null
                ? alarmEventRepository.findBySourceAndPayloadHashAndDeletedAtIsNull(source, payloadHash)
                : alarmEventRepository.findBySourceAndSourceAlarmIdAndDeletedAtIsNull(source, sourceAlarmId);
        if (duplicate.isPresent()) {
            AlarmEventEntity event = duplicate.get();
            return new AlarmWebhookResponse(true, "DUPLICATE", event.getAlarmId(), "Duplicate alarm payload ignored");
        }

        String deviceSerial = firstText(payload, "deviceSerial", "device_serial", "serial", "deviceNo");
        Integer channelNo = firstInt(payload, "channelNo", "channel_no", "channel");
        String externalType = firstText(payload, "alarmType", "alarm_type", "eventType", "type", "alarmName", "messageType");
        EzvizAlarmTypeMappingEntity mapping = mappingService.findEnabled(externalType).orElse(null);
        String mappedType = mapping == null ? null : mapping.getMappedEventType();
        LocalDateTime eventTime = firstTime(payload, "alarmTime", "alarm_time", "eventTime", "event_time", "time", "occurredAt");
        if (eventTime == null) {
            eventTime = LocalDateTime.now(DEFAULT_ZONE);
        }

        AlarmEventEntity rawEvent = new AlarmEventEntity();
        rawEvent.setProjectId(projectId);
        rawEvent.setSource(source);
        rawEvent.setSourceAlarmId(sourceAlarmId);
        rawEvent.setPayloadHash(payloadHash);
        rawEvent.setDeviceSerial(deviceSerial);
        rawEvent.setChannelNo(channelNo);
        rawEvent.setExternalAlarmType(externalType);
        rawEvent.setMappedEventType(mappedType);
        rawEvent.setEventTime(eventTime);
        rawEvent.setRawPayload(rawPayload);
        rawEvent = alarmEventRepository.save(rawEvent);

        if (deviceSerial == null || deviceSerial.isBlank()) {
            markStatus(rawEvent, "UNMATCHED", "Missing deviceSerial");
            return new AlarmWebhookResponse(true, "UNMATCHED", null, "Device serial missing");
        }

        DeviceEntity device = deviceRepository.findByDeviceSerialAndDeletedAtIsNull(deviceSerial).orElse(null);
        if (device == null) {
            markStatus(rawEvent, "UNMATCHED", "Device not found: " + deviceSerial);
            return new AlarmWebhookResponse(true, "UNMATCHED", null, "Device not found");
        }

        if (mapping == null) {
            markStatus(rawEvent, "UNMAPPED", "Alarm type is not mapped: " + externalType);
            return new AlarmWebhookResponse(true, "UNMAPPED", null, "Alarm type is not mapped");
        }

        if (channelNo == null) {
            if (device.getChannelCount() != null && device.getChannelCount() > 1) {
                markStatus(rawEvent, "UNMATCHED_CHANNEL", "Missing channelNo for multi-channel device: " + deviceSerial);
                return new AlarmWebhookResponse(true, "UNMATCHED_CHANNEL", null, "Channel number missing for multi-channel device");
            }
            channelNo = 1;
            rawEvent.setChannelNo(channelNo);
            alarmEventRepository.save(rawEvent);
        }

        CameraPointEntity point = cameraPointRepository
                .findFirstByDeviceIdAndChannelNoAndDeletedAtIsNullOrderByIdAsc(device.getId(), channelNo)
                .orElse(null);
        if (point == null) {
            markStatus(rawEvent, "UNMATCHED_CHANNEL", "Camera point not found for channel " + channelNo);
            return new AlarmWebhookResponse(true, "UNMATCHED_CHANNEL", null, "Camera point not found");
        }

        var rule = alarmRuleRepository.findEnabledRule(projectId, mappedType).orElse(null);
        String alarmLevel = rule == null ? mapping.getAlarmLevel() : rule.getAlarmLevel();
        Long ruleId = rule == null ? null : rule.getId();

        AiEventEntity aiEvent = new AiEventEntity();
        aiEvent.setProjectId(projectId);
        aiEvent.setAreaId(point.getAreaId());
        aiEvent.setDeviceId(device.getId());
        aiEvent.setPointId(point.getId());
        aiEvent.setPolicyId(null);
        aiEvent.setEventNo(newBusinessNo("EVT", eventTime));
        aiEvent.setEventType(mappedType);
        aiEvent.setConfidence(firstDecimal(payload, "confidence", "score", "probability"));
        aiEvent.setEventTime(eventTime);
        aiEvent.setNormalizedStatus("ALARMED");
        aiEvent.setRawPayload(rawPayload);
        aiEvent = aiEventRepository.save(aiEvent);

        saveEvidence(aiEvent.getId(), payload, "SNAPSHOT", "picUrl", "imageUrl", "snapshotUrl", "alarmPicUrl");
        saveEvidence(aiEvent.getId(), payload, "VIDEO_CLIP", "videoUrl", "recordUrl", "playbackUrl");

        AlarmEntity alarm = new AlarmEntity();
        alarm.setProjectId(projectId);
        alarm.setAreaId(point.getAreaId());
        alarm.setDeviceId(device.getId());
        alarm.setPointId(point.getId());
        alarm.setEventId(aiEvent.getId());
        alarm.setRuleId(ruleId);
        alarm.setOwnerUserId(null);
        alarm.setAlarmNo(newBusinessNo("ALM", eventTime));
        alarm.setAlarmType(mappedType);
        alarm.setAlarmLevel(alarmLevel);
        alarm.setAlarmTitle(buildAlarmTitle(mappedType, point.getPointName()));
        alarm.setAlarmStatus("PENDING_CONFIRM");
        alarm.setOccurredAt(eventTime);
        alarm = alarmRepository.save(alarm);

        AlarmRawEntity rawEntity = new AlarmRawEntity();
        rawEntity.setAlarmId(alarm.getId());
        rawEntity.setSourceType(source);
        rawEntity.setRawPayload(rawPayload);
        rawEntity.setRawHash(payloadHash);
        rawEntity.setReceivedAt(LocalDateTime.now(DEFAULT_ZONE));
        alarmRawRepository.save(rawEntity);

        DisposalTaskEntity task = new DisposalTaskEntity();
        task.setProjectId(projectId);
        task.setAlarmId(alarm.getId());
        task.setTaskNo(newBusinessNo("TASK", eventTime));
        task.setTaskTitle(alarm.getAlarmNo() + " disposal task");
        task.setTaskStatus("PENDING_CONFIRM");
        task.setDueAt(eventTime.plusHours(1));
        task = taskRepository.save(task);

        DisposalLogEntity generatedLog = new DisposalLogEntity();
        generatedLog.setTaskId(task.getId());
        generatedLog.setAlarmId(alarm.getId());
        generatedLog.setActionType("GENERATED");
        generatedLog.setActionNote("Alarm generated from EZVIZ payload");
        generatedLog.setOperatedAt(eventTime);
        logRepository.save(generatedLog);

        rawEvent.setProcessStatus("PROCESSED");
        rawEvent.setProcessMessage("Processed by mapping " + externalType + " -> " + mappedType);
        rawEvent.setAiEventId(aiEvent.getId());
        rawEvent.setAlarmId(alarm.getId());
        alarmEventRepository.save(rawEvent);

        notificationService.notifyAlarmCreated(projectId, alarm.getId(), alarm.getAlarmTitle(), "告警已生成，请及时确认处理。");

        return new AlarmWebhookResponse(true, "PROCESSED", alarm.getId(), "Alarm processed");
    }

    private void markStatus(AlarmEventEntity event, String status, String message) {
        event.setProcessStatus(status);
        event.setProcessMessage(message);
        alarmEventRepository.save(event);
        log.warn("EZVIZ alarm payload status={}, rawEventId={}, message={}", status, event.getId(), message);
    }

    private void saveEvidence(Long eventId, JsonNode payload, String evidenceType, String... fields) {
        String url = firstText(payload, fields);
        if (url == null || url.isBlank()) {
            return;
        }
        EventEvidenceEntity evidence = new EventEvidenceEntity();
        evidence.setEventId(eventId);
        evidence.setEvidenceType(evidenceType);
        evidence.setEvidenceUrl(url);
        evidence.setThumbnailUrl(firstText(payload, "thumbnailUrl", "thumbUrl"));
        evidence.setBboxJson(payload.has("bbox") ? payload.path("bbox").toString() : null);
        evidence.setSource("EZVIZ");
        evidenceRepository.save(evidence);
    }

    private String buildAlarmTitle(String mappedType, String pointName) {
        return pointName + " " + mappedType + " alarm";
    }

    private String newBusinessNo(String prefix, LocalDateTime time) {
        return prefix + "-" + time.format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss")) + "-" + System.nanoTime();
    }

    private String toJson(JsonNode payload) {
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException exception) {
            throw new IllegalArgumentException("Invalid JSON payload", exception);
        }
    }

    private String sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }

    private String firstText(JsonNode node, String... fields) {
        for (String field : fields) {
            JsonNode value = node.path(field);
            if (!value.isMissingNode() && !value.isNull()) {
                String text = value.asText(null);
                if (text != null && !text.isBlank()) {
                    return text;
                }
            }
        }
        return null;
    }

    private Integer firstInt(JsonNode node, String... fields) {
        for (String field : fields) {
            JsonNode value = node.path(field);
            if (value.isInt()) {
                return value.asInt();
            }
            if (value.isTextual()) {
                try {
                    return Integer.parseInt(value.asText());
                } catch (NumberFormatException ignored) {
                    return null;
                }
            }
        }
        return null;
    }

    private BigDecimal firstDecimal(JsonNode node, String... fields) {
        for (String field : fields) {
            JsonNode value = node.path(field);
            if (value.isNumber()) {
                return value.decimalValue();
            }
            if (value.isTextual()) {
                try {
                    return new BigDecimal(value.asText());
                } catch (NumberFormatException ignored) {
                    return BigDecimal.valueOf(0.8);
                }
            }
        }
        return BigDecimal.valueOf(0.8);
    }

    private LocalDateTime firstTime(JsonNode node, String... fields) {
        for (String field : fields) {
            JsonNode value = node.path(field);
            if (value.isNumber()) {
                long epoch = value.asLong();
                if (epoch > 9_999_999_999L) {
                    return LocalDateTime.ofInstant(Instant.ofEpochMilli(epoch), DEFAULT_ZONE);
                }
                return LocalDateTime.ofInstant(Instant.ofEpochSecond(epoch), DEFAULT_ZONE);
            }
            if (value.isTextual() && !value.asText().isBlank()) {
                String text = value.asText();
                try {
                    return LocalDateTime.parse(text, EZVIZ_TIME_FORMATTER);
                } catch (DateTimeParseException ignored) {
                    try {
                        return LocalDateTime.parse(text);
                    } catch (DateTimeParseException ignoredAgain) {
                        return null;
                    }
                }
            }
        }
        return null;
    }
}
