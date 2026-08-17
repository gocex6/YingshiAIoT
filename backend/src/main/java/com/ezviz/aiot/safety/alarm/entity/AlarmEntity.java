package com.ezviz.aiot.safety.alarm.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "alarm")
public class AlarmEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "project_id", nullable = false)
    private Long projectId;

    @Column(name = "area_id", nullable = false)
    private Long areaId;

    @Column(name = "device_id", nullable = false)
    private Long deviceId;

    @Column(name = "point_id")
    private Long pointId;

    @Column(name = "event_id")
    private Long eventId;

    @Column(name = "rule_id")
    private Long ruleId;

    @Column(name = "owner_user_id")
    private Long ownerUserId;

    @Column(name = "alarm_no", nullable = false, length = 80)
    private String alarmNo;

    @Column(name = "alarm_type", nullable = false, length = 40)
    private String alarmType;

    @Column(name = "alarm_level", nullable = false, length = 24)
    private String alarmLevel;

    @Column(name = "alarm_title", nullable = false, length = 160)
    private String alarmTitle;

    @Column(name = "alarm_status", nullable = false, length = 24)
    private String alarmStatus = "PENDING_CONFIRM";

    @Column(name = "occurred_at", nullable = false)
    private LocalDateTime occurredAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getAlarmNo() {
        return alarmNo;
    }

    public Long getProjectId() {
        return projectId;
    }

    public String getAlarmStatus() {
        return alarmStatus;
    }

    public String getAlarmTitle() {
        return alarmTitle;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public void setAreaId(Long areaId) {
        this.areaId = areaId;
    }

    public void setDeviceId(Long deviceId) {
        this.deviceId = deviceId;
    }

    public void setPointId(Long pointId) {
        this.pointId = pointId;
    }

    public void setEventId(Long eventId) {
        this.eventId = eventId;
    }

    public void setRuleId(Long ruleId) {
        this.ruleId = ruleId;
    }

    public void setOwnerUserId(Long ownerUserId) {
        this.ownerUserId = ownerUserId;
    }

    public void setAlarmNo(String alarmNo) {
        this.alarmNo = alarmNo;
    }

    public void setAlarmType(String alarmType) {
        this.alarmType = alarmType;
    }

    public void setAlarmLevel(String alarmLevel) {
        this.alarmLevel = alarmLevel;
    }

    public void setAlarmTitle(String alarmTitle) {
        this.alarmTitle = alarmTitle;
    }

    public void setAlarmStatus(String alarmStatus) {
        this.alarmStatus = alarmStatus;
    }

    public void setOccurredAt(LocalDateTime occurredAt) {
        this.occurredAt = occurredAt;
    }

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }
}
