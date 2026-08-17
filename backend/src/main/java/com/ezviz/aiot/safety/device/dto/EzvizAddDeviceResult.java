package com.ezviz.aiot.safety.device.dto;

public record EzvizAddDeviceResult(
        String code,
        String message,
        boolean success
) {
    public boolean needsAuthorization() {
        return "60058".equals(code) || "60085".equals(code) || "60086".equals(code);
    }

    public boolean isAlreadyAdded() {
        return "20017".equals(code);
    }

    public boolean isInvalidCode() {
        return "20010".equals(code);
    }

    public boolean isDeviceNotExist() {
        return "20002".equals(code);
    }

    public boolean isDeviceOffline() {
        return "20007".equals(code);
    }
}
