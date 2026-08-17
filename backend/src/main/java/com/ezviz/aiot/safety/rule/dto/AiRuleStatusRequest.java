package com.ezviz.aiot.safety.rule.dto;

import jakarta.validation.constraints.NotBlank;

public record AiRuleStatusRequest(@NotBlank String status) {
}
