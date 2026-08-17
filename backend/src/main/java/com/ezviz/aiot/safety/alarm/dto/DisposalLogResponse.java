package com.ezviz.aiot.safety.alarm.dto;

import java.time.LocalDateTime;

public record DisposalLogResponse(
        Long id,
        String actionType,
        String actionNote,
        String attachmentJson,
        LocalDateTime operatedAt,
        String operatorName
) {
}
