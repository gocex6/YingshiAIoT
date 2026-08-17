package com.ezviz.aiot.safety.system.dto;

import java.util.List;

public record SystemUserResponse(
        Long id,
        String username,
        String displayName,
        String phone,
        String email,
        String userType,
        String status,
        List<String> roleCodes
) {
}
