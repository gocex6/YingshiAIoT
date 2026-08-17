package com.ezviz.aiot.safety.rule.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record AiRuleRequest(
        @NotBlank String policyName,
        @NotBlank String detectType,
        @NotNull @DecimalMin("0.0001") @DecimalMax("1.0000") BigDecimal threshold,
        @NotBlank String alarmLevel,
        @NotNull @Positive Integer cooldownSeconds,
        @NotBlank String targetType,
        @NotNull @Positive Long targetId,
        @NotBlank String status
) {
}
