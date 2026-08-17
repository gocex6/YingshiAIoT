package com.ezviz.aiot.safety.aidetection.dto;

public record AiDetectionResponse(
        boolean detected,
        String detectionType,
        int targetCount,
        String rawResultJson,
        Long recordId
) {}
