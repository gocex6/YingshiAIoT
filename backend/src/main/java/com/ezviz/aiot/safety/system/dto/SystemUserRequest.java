package com.ezviz.aiot.safety.system.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public record SystemUserRequest(
        @NotBlank @Size(max = 64) String username,
        @Size(max = 64) String password,
        @NotBlank @Size(max = 80) String displayName,
        @Size(max = 32) String phone,
        @Size(max = 120) String email,
        @NotBlank @Size(max = 32) String userType,
        @NotBlank String status,
        List<String> roleCodes
) {
}
