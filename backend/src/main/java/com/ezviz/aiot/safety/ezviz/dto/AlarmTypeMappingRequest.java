package com.ezviz.aiot.safety.ezviz.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AlarmTypeMappingRequest(
        @NotBlank String externalName,
        @NotBlank String mappedEventType,
        @NotBlank String alarmLevel,
        @NotNull Boolean enabled,
        String sourceVersion
) {
}
