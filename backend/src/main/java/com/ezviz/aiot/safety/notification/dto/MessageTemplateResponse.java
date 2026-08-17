package com.ezviz.aiot.safety.notification.dto;

public record MessageTemplateResponse(
        Long id,
        String templateCode,
        String templateName,
        String channel,
        String titleTemplate,
        String contentTemplate,
        String status
) {
}
