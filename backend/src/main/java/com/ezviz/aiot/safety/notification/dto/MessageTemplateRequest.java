package com.ezviz.aiot.safety.notification.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MessageTemplateRequest(
        @NotBlank @Size(max = 64) String templateCode,
        @NotBlank @Size(max = 120) String templateName,
        @NotBlank String channel,
        @NotBlank @Size(max = 160) String titleTemplate,
        @NotBlank @Size(max = 1000) String contentTemplate,
        @NotBlank String status
) {
}
