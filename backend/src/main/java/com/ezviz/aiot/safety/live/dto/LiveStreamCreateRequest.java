package com.ezviz.aiot.safety.live.dto;

import jakarta.validation.constraints.NotBlank;

public record LiveStreamCreateRequest(
        @NotBlank String deviceSerial,
        @NotBlank String startTime,
        @NotBlank String endTime,
        int channelNo,
        int accessType,
        boolean enableRecord,
        String recordSpaceId,
        int recordDuration,
        int recordFormat,
        int delayTime
) {
}
