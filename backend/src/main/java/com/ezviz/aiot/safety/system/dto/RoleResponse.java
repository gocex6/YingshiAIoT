package com.ezviz.aiot.safety.system.dto;

import java.util.List;

public record RoleResponse(
        Long id,
        String roleCode,
        String roleName,
        String description,
        List<String> permissionCodes
) {
}
