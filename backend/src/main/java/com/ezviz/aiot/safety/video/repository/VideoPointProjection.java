package com.ezviz.aiot.safety.video.repository;

public interface VideoPointProjection {
    Long getPointId();
    Long getProjectId();
    String getPointName();
    Long getDeviceId();
    String getDeviceSerial();
    String getDeviceName();
    String getDeviceType();
    Integer getChannelNo();
    String getChannelStatus();
    String getAreaName();
    String getOnlineStatus();
    String getRiskType();
    String getCapabilityJson();
}
