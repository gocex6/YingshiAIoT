package com.ezviz.aiot.safety.alarm.dto;

import java.util.List;

public record RectifyAlarmRequest(
        Long operatorUserId,
        String note,
        List<String> attachments
) {
}
