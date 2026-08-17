package com.ezviz.aiot.safety.video.dto;

import java.time.LocalDateTime;

public record VideoAddressResponse(
        String url,
        Integer protocol,
        String expireTime,
        String deviceSerial,
        Integer channelNo,
        LocalDateTime startTime,
        LocalDateTime endTime
) {
}
