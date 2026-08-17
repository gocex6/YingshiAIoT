package com.ezviz.aiot.safety.rule.dto;

import java.math.BigDecimal;

public record AiRuleResponse(
        Long id,
        String policyCode,
        String policyName,
        String detectType,
        BigDecimal threshold,
        String alarmLevel,
        Integer cooldownSeconds,
        String status,
        String targetType,
        Long targetId,
        String targetName
) {
}
