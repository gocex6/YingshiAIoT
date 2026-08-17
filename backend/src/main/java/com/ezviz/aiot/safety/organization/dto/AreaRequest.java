package com.ezviz.aiot.safety.organization.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AreaRequest(
        @NotNull Long projectId,
        Long parentId,
        @NotBlank @Size(max = 64) String areaCode,
        @NotBlank @Size(max = 120) String areaName,
        @NotBlank String riskLevel,
        @Size(max = 255) String description,
        @NotBlank String status
) {
}
