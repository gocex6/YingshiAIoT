package com.ezviz.aiot.safety.organization.dto;

public record TeamResponse(
        Long id,
        Long projectId,
        String teamCode,
        String teamName,
        String leaderName,
        String leaderPhone,
        String status
) {
}
