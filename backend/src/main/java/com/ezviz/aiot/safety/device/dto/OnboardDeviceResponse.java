package com.ezviz.aiot.safety.device.dto;

public record OnboardDeviceResponse(
        String deviceSerial,
        String deviceName,
        String status,
        boolean authorizationRequired,
        String message
) {
    public static OnboardDeviceResponse success(String deviceSerial, String deviceName) {
        return new OnboardDeviceResponse(deviceSerial, deviceName, "ADDED", false, "设备添加成功");
    }

    public static OnboardDeviceResponse authorizationNeeded(String deviceSerial, String message) {
        return new OnboardDeviceResponse(deviceSerial, null, "AUTHORIZING", true, message);
    }

    public static OnboardDeviceResponse failed(String deviceSerial, String message) {
        return new OnboardDeviceResponse(deviceSerial, null, "FAILED", false, message);
    }

    public static OnboardDeviceResponse alreadyAdded(String deviceSerial) {
        return new OnboardDeviceResponse(deviceSerial, null, "ALREADY_ADDED", false, "设备已存在于当前账号下");
    }
}
