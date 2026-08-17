package com.ezviz.aiot.safety.face.dto;

import java.time.LocalDateTime;

public record FaceRecordResponse(
        Long id,
        String faceId,
        Long personnelId,
        String faceName,
        String personnelName,
        String imageBase64,
        String status,
        LocalDateTime createdAt
) {}
