package com.ezviz.aiot.safety.face.dto;

import jakarta.validation.constraints.NotBlank;

public record FaceCompareRequest(@NotBlank String image1, @NotBlank String image2) {
}
