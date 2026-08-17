package com.ezviz.aiot.safety.notification.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record NotificationRequest(
        @NotNull Long projectId,
        Long alarmId,
        @NotNull Long receiverUserId,
        @NotBlank String channel,
        @NotBlank @Size(max = 160) String title,
        @NotBlank @Size(max = 1000) String content
) {
}
