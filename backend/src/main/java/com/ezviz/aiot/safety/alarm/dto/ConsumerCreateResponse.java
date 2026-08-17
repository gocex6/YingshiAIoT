package com.ezviz.aiot.safety.alarm.dto;

public record ConsumerCreateResponse(
        String consumerId,
        String consumerName,
        String status
) {}