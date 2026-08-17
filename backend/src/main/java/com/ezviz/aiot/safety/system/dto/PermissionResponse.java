package com.ezviz.aiot.safety.system.dto;

public record PermissionResponse(
        Long id,
        String permissionCode,
        String permissionName,
        String resourceType
) {
}
