package com.ezviz.aiot.safety.aimodel.dto;

import jakarta.validation.constraints.NotBlank;

public record AiModelDetectRequest(
        @NotBlank String image,
        Double conf
) {}
