package com.ezviz.aiot.safety.security;

import java.util.List;

public record AuthenticatedUser(
        Long id,
        String username,
        String displayName,
        String role,
        String roleCode,
        Long projectId,
        List<String> permissions
) {
}
