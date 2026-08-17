package com.ezviz.aiot.safety.aidetection.dto;

import jakarta.validation.constraints.NotBlank;

public record AiDetectionRequest(
        @NotBlank String image,
        String deviceSerial,
        Long projectId
) {}
