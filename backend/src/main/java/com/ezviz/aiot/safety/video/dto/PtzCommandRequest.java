package com.ezviz.aiot.safety.video.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PtzCommandRequest(
        @NotNull
        Long pointId,

        @NotBlank
        String command,

        @Min(1)
        @Max(8)
        Integer speed
) {
}
