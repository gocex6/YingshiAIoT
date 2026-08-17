package com.ezviz.aiot.safety.ezviz.dto;

public record AlarmTypeMappingResponse(
        Long id,
        String externalType,
        String externalName,
        String mappedEventType,
        String alarmLevel,
        Boolean enabled,
        String sourceVersion
) {
}
