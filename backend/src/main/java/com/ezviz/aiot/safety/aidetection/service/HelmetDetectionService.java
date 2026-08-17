package com.ezviz.aiot.safety.aidetection.service;

import com.ezviz.aiot.safety.aidetection.client.EzvizAiDetectionClient;
import com.ezviz.aiot.safety.aidetection.dto.AiDetectionRequest;
import com.ezviz.aiot.safety.aidetection.dto.AiDetectionResponse;
import com.ezviz.aiot.safety.aidetection.dto.DetectionRecordItem;
import com.ezviz.aiot.safety.aidetection.entity.AiDetectionRecordEntity;
import com.ezviz.aiot.safety.aidetection.repository.AiDetectionRecordRepository;
import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class HelmetDetectionService {

    private static final Logger log = LoggerFactory.getLogger(HelmetDetectionService.class);
    private static final String DETECTION_TYPE = "helmet";

    private final EzvizAiDetectionClient client;
    private final AiDetectionRecordRepository recordRepo;

    public HelmetDetectionService(EzvizAiDetectionClient client, AiDetectionRecordRepository recordRepo) {
        this.client = client;
        this.recordRepo = recordRepo;
    }

    @Transactional
    public AiDetectionResponse detect(AiDetectionRequest request) {
        JsonNode data = client.detectHelmet(request.image(), request.deviceSerial());
        int targetCount = data.path("targetCount").asInt(data.path("total").asInt(0));
        boolean detected = targetCount > 0;

        AiDetectionRecordEntity record = new AiDetectionRecordEntity();
        record.setDetectionType(DETECTION_TYPE);
        record.setProjectId(request.projectId() != null ? request.projectId() : 1L);
        record.setDeviceSerial(request.deviceSerial());
        record.setResultJson(data.toString());
        record.setViolationCount(targetCount);
        record.setStatus("PROCESSED");
        record.setDetectedAt(LocalDateTime.now());
        recordRepo.save(record);

        log.info("Helmet detection completed: detected={} count={} recordId={}", detected, targetCount, record.getId());
        return new AiDetectionResponse(detected, DETECTION_TYPE, targetCount, data.toString(), record.getId());
    }

    public Page<DetectionRecordItem> getHistory(Long projectId, int page, int size) {
        Page<AiDetectionRecordEntity> records;
        if (projectId != null) {
            records = recordRepo.findByDetectionTypeAndProjectIdOrderByDetectedAtDesc(
                    DETECTION_TYPE, projectId, PageRequest.of(page, size));
        } else {
            records = recordRepo.findByDetectionTypeOrderByDetectedAtDesc(
                    DETECTION_TYPE, PageRequest.of(page, size));
        }
        return records.map(r -> new DetectionRecordItem(
                r.getId(), r.getDetectionType(), r.getProjectId(),
                r.getDeviceSerial(), r.getViolationCount(), r.getStatus(), r.getDetectedAt()));
    }
}
