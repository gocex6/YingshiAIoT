package com.ezviz.aiot.safety.face.dto;

import jakarta.validation.constraints.NotBlank;

public record JudgmentRequest(@NotBlank String judgment) {}
