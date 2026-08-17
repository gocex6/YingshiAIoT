package com.ezviz.aiot.safety.face.dto;

import jakarta.validation.constraints.NotBlank;

public record IdentityCheckRequest(@NotBlank String name, @NotBlank String certificateNo) {
}
