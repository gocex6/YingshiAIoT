package com.ezviz.aiot.safety.alarm.dto;

import java.util.List;

public record ConsumerListResponse(
        List<String> groups,
        String note
) {}