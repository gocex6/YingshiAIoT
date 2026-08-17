package com.ezviz.aiot.safety.device.dto;

import jakarta.validation.constraints.NotBlank;

public record OnboardDeviceRequest(
        @NotBlank String deviceSerial,
        @NotBlank String validateCode,
        Long areaId,
        String location,
        String riskType
) {
}
