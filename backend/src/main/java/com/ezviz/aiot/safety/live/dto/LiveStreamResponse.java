package com.ezviz.aiot.safety.live.dto;

public record LiveStreamResponse(
        String streamId,
        int accessType,
        int status,
        int clientNum,
        double bitrate,
        double bandwidth,
        String latestPubTime
) {
}
