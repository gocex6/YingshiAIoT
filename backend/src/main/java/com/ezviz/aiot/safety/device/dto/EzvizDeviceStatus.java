package com.ezviz.aiot.safety.device.dto;

public record EzvizDeviceStatus(
        int privacyStatus,
        int pirStatus,
        int alarmSoundMode,
        int battryStatus,
        int lockSignal,
        int diskNum,
        String diskState,
        int cloudStatus,
        int nvrDiskNum,
        String nvrDiskState,
        String netAddress,
        int signal,
        int wakeUpStatus,
        String cloudType
) {
    public String cloudStatusText() {
        return switch (cloudStatus) {
            case -2 -> "不支持";
            case -1 -> "未开通";
            case 0 -> "未激活";
            case 1 -> "激活";
            case 2 -> "已过期";
            default -> "未知";
        };
    }

    public String diskStatusText() {
        if (diskState == null || diskState.isBlank() || diskNum <= 0) return "无SD卡";
        char first = diskState.charAt(0);
        return switch (first) {
            case '0' -> "正常";
            case '1' -> "存储介质错";
            case '2' -> "未格式化";
            case '3' -> "正在格式化";
            default -> "未知";
        };
    }

    public boolean hasSignal() {
        return signal > 0;
    }
}
