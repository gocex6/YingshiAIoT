package com.ezviz.aiot.safety.alarm.repository;

import java.time.LocalDateTime;

public interface AlarmListProjection {
    Long getId();
    String getAlarmNo();
    LocalDateTime getOccurredAt();
    Long getDeviceId();
    String getDeviceName();
    String getDeviceSerial();
    String getLocation();
    String getAreaName();
    String getAlarmType();
    String getAlarmLevel();
    String getAlarmStatus();
}
