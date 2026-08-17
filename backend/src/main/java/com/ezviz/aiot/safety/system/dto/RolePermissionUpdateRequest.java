package com.ezviz.aiot.safety.system.dto;

import jakarta.validation.constraints.NotNull;

import java.util.List;

public record RolePermissionUpdateRequest(
        @NotNull List<String> permissionCodes
) {
}
