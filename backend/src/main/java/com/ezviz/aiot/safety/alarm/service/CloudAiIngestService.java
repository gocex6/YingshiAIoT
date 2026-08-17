package com.ezviz.aiot.safety.alarm.service;

import com.ezviz.aiot.safety.alarm.client.EzvizAiClient;
import com.ezviz.aiot.safety.alarm.entity.CloudAiEventEntity;
import com.ezviz.aiot.safety.alarm.repository.CloudAiEventRepository;
import com.ezviz.aiot.safety.device.entity.DeviceEntity;
import com.ezviz.aiot.safety.device.repository.DeviceRepository;
import com.ezviz.aiot.safety.video.entity.CameraPointEntity;
import com.ezviz.aiot.safety.video.repository.CameraPointRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class CloudAiIngestService {

    private static final Logger log = LoggerFactory.getLogger(CloudAiIngestService.class);

    private final EzvizAiClient aiClient;
    private final CloudAiEventRepository repository;
    private final DeviceRepository deviceRepository;
    private final CameraPointRepository cameraPointRepository;
    private final ObjectMapper objectMapper;

    public CloudAiIngestService(EzvizAiClient aiClient, CloudAiEventRepository repository,
                                DeviceRepository deviceRepository, CameraPointRepository cameraPointRepository,
                                ObjectMapper objectMapper) {
        this.aiClient = aiClient;
        this.repository = repository;
        this.deviceRepository = deviceRepository;
        this.cameraPointRepository = cameraPointRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public CloudAiEventEntity detectHelmet(Long projectId, String image, int dataType, String deviceSerial, Integer channelNo) {
        JsonNode result = aiClient.detectHelmet(image, dataType);
        return saveEvent(projectId, "HELMET", "helmet", result, deviceSerial, channelNo);
    }

    @Transactional
    public CloudAiEventEntity detectPerson(Long projectId, String image, int dataType, String deviceSerial, Integer channelNo) {
        JsonNode result = aiClient.detectPerson(image, dataType);
        return saveEvent(projectId, "PERSON", "person", result, deviceSerial, channelNo);
    }

    private CloudAiEventEntity saveEvent(Long projectId, String eventType, String serviceType, JsonNode result,
                                          String deviceSerial, Integer channelNo) {
        CloudAiEventEntity entity = new CloudAiEventEntity();
        entity.setProjectId(projectId);
        entity.setEventType(eventType);
        entity.setServiceType(serviceType);
        entity.setEventTime(LocalDateTime.now());

        if (deviceSerial != null) {
            DeviceEntity device = deviceRepository.findByDeviceSerialAndDeletedAtIsNull(deviceSerial).orElse(null);
            if (device != null) {
                entity.setDeviceId(device.getId());
                if (channelNo != null) {
                    CameraPointEntity point = cameraPointRepository
                            .findFirstByDeviceIdAndChannelNoAndDeletedAtIsNullOrderByIdAsc(device.getId(), channelNo)
                            .orElse(null);
                    if (point != null) entity.setPointId(point.getId());
                }
            }
        }

        try {
            if (result.isArray() && !result.isEmpty()) {
                JsonNode first = result.get(0);
                entity.setConfidence(BigDecimal.valueOf(0.85));
                entity.setRawPayload(objectMapper.writeValueAsString(first));
            } else {
                entity.setRawPayload(objectMapper.writeValueAsString(result));
            }
        } catch (Exception e) {
            log.warn("Failed to serialize cloud AI result", e);
        }

        entity = repository.save(entity);
        log.info("Cloud AI event saved: id={}, type={}, serviceType={}", entity.getId(), eventType, serviceType);
        return entity;
    }
}
