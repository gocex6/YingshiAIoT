package com.ezviz.aiot.safety.organization.dto;

public record PersonnelResponse(
        Long id,
        Long projectId,
        Long teamId,
        String teamName,
        Long userId,
        String personnelNo,
        String name,
        String phone,
        String roleType,
        String certificateNo,
        String status
) {
}
