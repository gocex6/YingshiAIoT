package com.ezviz.aiot.safety.organization.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TeamRequest(
        @NotNull Long projectId,
        @NotBlank @Size(max = 64) String teamCode,
        @NotBlank @Size(max = 120) String teamName,
        @Size(max = 80) String leaderName,
        @Size(max = 32) String leaderPhone,
        @NotBlank String status
) {
}
