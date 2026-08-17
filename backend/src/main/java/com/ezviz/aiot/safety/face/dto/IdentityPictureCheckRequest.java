package com.ezviz.aiot.safety.face.dto;

import jakarta.validation.constraints.NotBlank;

public record IdentityPictureCheckRequest(
        @NotBlank String name,
        @NotBlank String certificateNo,
        @NotBlank String image
) {
}
