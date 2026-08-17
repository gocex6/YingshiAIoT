package com.ezviz.aiot.safety.device.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateDeviceRequest(
        @NotBlank
        @Size(max = 120)
        String deviceName,

        @Size(max = 255)
        String location,

        @Size(max = 255)
        String remark
) {
}
