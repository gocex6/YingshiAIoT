package com.ezviz.aiot.safety.organization.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PersonnelRequest(
        @NotNull Long projectId,
        Long teamId,
        Long userId,
        @NotBlank @Size(max = 64) String personnelNo,
        @NotBlank @Size(max = 80) String name,
        @Size(max = 32) String phone,
        @NotBlank @Size(max = 40) String roleType,
        @Size(max = 80) String certificateNo,
        @NotBlank String status
) {
}
