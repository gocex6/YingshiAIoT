package com.ezviz.aiot.safety.organization.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ElectronicFenceRequest(
        @NotNull Long projectId,
        @NotNull Long areaId,
        @NotBlank @Size(max = 64) String fenceCode,
        @NotBlank @Size(max = 120) String fenceName,
        @NotBlank @Size(max = 40) String riskType,
        @NotBlank String geometryJson,
        @NotBlank String status
) {
}
