package com.ezviz.aiot.safety.device.dto;

public record EzvizCaptureResult(
        String picUrl,
        String code,
        String message
) {
    public boolean success() {
        return "200".equals(code);
    }
}
