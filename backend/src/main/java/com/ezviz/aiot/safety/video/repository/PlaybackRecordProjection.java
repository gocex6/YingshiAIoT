package com.ezviz.aiot.safety.video.repository;

import java.time.LocalDateTime;

public interface PlaybackRecordProjection {
    Long getId();
    Long getPointId();
    String getPointName();
    String getDeviceName();
    String getDeviceSerial();
    String getRecordType();
    LocalDateTime getStartedAt();
    LocalDateTime getEndedAt();
    String getPlaybackUrl();
}
