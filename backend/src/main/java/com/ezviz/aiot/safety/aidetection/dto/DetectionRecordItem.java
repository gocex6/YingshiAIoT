package com.ezviz.aiot.safety.aidetection.dto;

import java.time.LocalDateTime;

public record DetectionRecordItem(
        Long id,
        String detectionType,
        Long projectId,
        String deviceSerial,
        int violationCount,
        String status,
        LocalDateTime detectedAt
) {}
