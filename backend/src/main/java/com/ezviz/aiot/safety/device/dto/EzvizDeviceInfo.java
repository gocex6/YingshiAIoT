package com.ezviz.aiot.safety.device.dto;

public record EzvizDeviceInfo(
        String deviceSerial,
        String deviceName,
        String model,
        String category,
        int status,
        int defence,
        int isEncrypt,
        int alarmSoundMode,
        int offlineNotify,
        String netType,
        String signal
) {
    public boolean isOnline() {
        return status == 1;
    }

    public boolean isEncrypted() {
        return isEncrypt == 1;
    }
}
