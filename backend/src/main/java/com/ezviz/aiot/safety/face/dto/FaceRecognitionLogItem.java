package com.ezviz.aiot.safety.face.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record FaceRecognitionLogItem(
        Long id,
        Long projectId,
        String deviceSerial,
        Integer channelNo,
        String captureUrl,
        String recognizedName,
        String faceId,
        BigDecimal similarity,
        String adminJudgment,
        String errorNote,
        Long judgedBy,
        LocalDateTime judgedAt,
        LocalDateTime createdAt,
        String rawResponseJson
) {}
