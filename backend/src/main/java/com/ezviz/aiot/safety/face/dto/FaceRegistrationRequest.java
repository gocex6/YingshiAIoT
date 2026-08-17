package com.ezviz.aiot.safety.face.dto;

import jakarta.validation.constraints.NotBlank;

public record FaceRegistrationRequest(
        @NotBlank String collectionId,
        @NotBlank String image,
        String name,
        String sex,
        String certificateType,
        String certificateNo,
        String phone
) {
}
