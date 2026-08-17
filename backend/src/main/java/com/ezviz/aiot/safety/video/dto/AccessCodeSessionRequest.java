package com.ezviz.aiot.safety.video.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AccessCodeSessionRequest(
        @NotNull
        Long pointId,

        @NotBlank
        @Size(max = 32)
        String accessCode
) {
}
