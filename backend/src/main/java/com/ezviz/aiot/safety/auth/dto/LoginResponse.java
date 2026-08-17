package com.ezviz.aiot.safety.auth.dto;

public record LoginResponse(
        String token,
        AuthUserResponse user
) {
}
