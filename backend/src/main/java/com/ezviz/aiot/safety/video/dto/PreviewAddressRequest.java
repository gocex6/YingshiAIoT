package com.ezviz.aiot.safety.video.dto;

import jakarta.validation.constraints.NotNull;

public record PreviewAddressRequest(
        @NotNull
        Long pointId,
        Integer quality
) {
}
