package com.ezviz.aiot.safety.organization.dto;

public record ElectronicFenceResponse(
        Long id,
        Long projectId,
        Long areaId,
        String areaName,
        String fenceCode,
        String fenceName,
        String riskType,
        String geometryJson,
        String status
) {
}
