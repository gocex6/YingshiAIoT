package com.ezviz.aiot.safety.alarm.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "alarm_events")
public class AlarmEventEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "project_id", nullable = false)
    private Long projectId;

    @Column(name = "source", nullable = false, length = 24)
    private String source;

    @Column(name = "source_alarm_id", length = 120)
    private String sourceAlarmId;

    @Column(name = "payload_hash", nullable = false, length = 64)
    private String payloadHash;

    @Column(name = "device_serial", length = 80)
    private String deviceSerial;

    @Column(name = "channel_no")
    private Integer channelNo;

    @Column(name = "external_alarm_type", length = 120)
    private String externalAlarmType;

    @Column(name = "mapped_event_type", length = 40)
    private String mappedEventType;

    @Column(name = "event_time")
    private LocalDateTime eventTime;

    @Column(name = "raw_payload", nullable = false, columnDefinition = "json")
    private String rawPayload;

    @Column(name = "process_status", nullable = false, length = 24)
    private String processStatus = "RECEIVED";

    @Column(name = "process_message", length = 500)
    private String processMessage;

    @Column(name = "ai_event_id")
    private Long aiEventId;

    @Column(name = "alarm_id")
    private Long alarmId;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getSourceAlarmId() {
        return sourceAlarmId;
    }

    public void setSourceAlarmId(String sourceAlarmId) {
        this.sourceAlarmId = sourceAlarmId;
    }

    public String getPayloadHash() {
        return payloadHash;
    }

    public void setPayloadHash(String payloadHash) {
        this.payloadHash = payloadHash;
    }

    public String getDeviceSerial() {
        return deviceSerial;
    }

    public void setDeviceSerial(String deviceSerial) {
        this.deviceSerial = deviceSerial;
    }

    public Integer getChannelNo() {
        return channelNo;
    }

    public void setChannelNo(Integer channelNo) {
        this.channelNo = channelNo;
    }

    public String getExternalAlarmType() {
        return externalAlarmType;
    }

    public void setExternalAlarmType(String externalAlarmType) {
        this.externalAlarmType = externalAlarmType;
    }

    public String getMappedEventType() {
        return mappedEventType;
    }

    public void setMappedEventType(String mappedEventType) {
        this.mappedEventType = mappedEventType;
    }

    public LocalDateTime getEventTime() {
        return eventTime;
    }

    public void setEventTime(LocalDateTime eventTime) {
        this.eventTime = eventTime;
    }

    public String getRawPayload() {
        return rawPayload;
    }

    public void setRawPayload(String rawPayload) {
        this.rawPayload = rawPayload;
    }

    public String getProcessStatus() {
        return processStatus;
    }

    public void setProcessStatus(String processStatus) {
        this.processStatus = processStatus;
    }

    public String getProcessMessage() {
        return processMessage;
    }

    public void setProcessMessage(String processMessage) {
        this.processMessage = processMessage;
    }

    public Long getAiEventId() {
        return aiEventId;
    }

    public void setAiEventId(Long aiEventId) {
        this.aiEventId = aiEventId;
    }

    public Long getAlarmId() {
        return alarmId;
    }

    public void setAlarmId(Long alarmId) {
        this.alarmId = alarmId;
    }
}
