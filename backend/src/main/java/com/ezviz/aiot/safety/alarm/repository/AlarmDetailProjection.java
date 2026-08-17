package com.ezviz.aiot.safety.alarm.repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface AlarmDetailProjection {
    Long getId();
    String getAlarmNo();
    String getAlarmTitle();
    String getAlarmType();
    String getAlarmLevel();
    String getAlarmStatus();
    LocalDateTime getOccurredAt();
    Long getDeviceId();
    String getDeviceName();
    String getDeviceSerial();
    Long getPointId();
    String getPointName();
    String getLocation();
    String getAreaName();
    BigDecimal getConfidence();
    String getRawPayload();
}
