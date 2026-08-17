package com.ezviz.aiot.safety.organization.dto;

import java.util.List;

public record AreaResponse(
        Long id,
        Long projectId,
        Long parentId,
        String areaCode,
        String areaName,
        String riskLevel,
        String description,
        String status,
        List<AreaResponse> children
) {
}
