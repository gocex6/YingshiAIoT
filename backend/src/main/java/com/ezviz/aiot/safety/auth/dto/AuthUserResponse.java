package com.ezviz.aiot.safety.auth.dto;

import java.util.List;

public record AuthUserResponse(
        Long id,
        String name,
        String role,
        String roleCode,
        Long projectId,
        List<String> permissions
) {
}
