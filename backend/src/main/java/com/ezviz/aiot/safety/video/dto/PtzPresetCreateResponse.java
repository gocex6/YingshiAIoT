package com.ezviz.aiot.safety.video.dto;

public record PtzPresetCreateResponse(
        Long presetId,
        String presetName,
        Long pointId
) {}