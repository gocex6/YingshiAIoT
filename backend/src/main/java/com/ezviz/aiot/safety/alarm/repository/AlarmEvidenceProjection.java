package com.ezviz.aiot.safety.alarm.repository;

public interface AlarmEvidenceProjection {
    Long getId();
    String getEvidenceType();
    String getEvidenceUrl();
    String getThumbnailUrl();
    String getBboxJson();
    String getSource();
}
