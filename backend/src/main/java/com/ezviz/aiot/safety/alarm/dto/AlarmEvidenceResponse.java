package com.ezviz.aiot.safety.alarm.dto;

public record AlarmEvidenceResponse(
        Long id,
        String evidenceType,
        String evidenceUrl,
        String thumbnailUrl,
        String bboxJson,
        String source
) {
}
