package com.ezviz.aiot.safety.alarm.repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface AiEventListProjection {
    Long getId();
    String getEventNo();
    String getEventType();
    BigDecimal getConfidence();
    LocalDateTime getEventTime();
    String getNormalizedStatus();
    String getDeviceName();
    String getDeviceSerial();
    String getPointName();
    String getAreaName();
}
