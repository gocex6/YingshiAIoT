package com.ezviz.aiot.safety.ezviz.dto;

public record EzvizAuthResponse(
        int status,
        String code,
        String message,
        boolean success
) {
    public static EzvizAuthResponse success(int status) {
        return new EzvizAuthResponse(status, "200", "ok", true);
    }

    public static EzvizAuthResponse failed(String code, String message) {
        return new EzvizAuthResponse(0, code, message, false);
    }
}
