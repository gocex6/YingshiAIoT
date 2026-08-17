package com.ezviz.aiot.safety.notification.dto;

import java.time.LocalDateTime;

public record NotificationResponse(
        Long id,
        Long projectId,
        Long alarmId,
        Long receiverUserId,
        String receiverName,
        String channel,
        String title,
        String content,
        String sendStatus,
        String failureReason,
        LocalDateTime sentAt,
        LocalDateTime readAt
) {
}
