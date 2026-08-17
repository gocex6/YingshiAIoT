package com.ezviz.aiot.safety.alarm.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "ai_event")
public class AiEventEntity {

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

    @Column(name = "policy_id")
    private Long policyId;

    @Column(name = "event_no", nullable = false, length = 80)
    private String eventNo;

    @Column(name = "event_type", nullable = false, length = 40)
    private String eventType;

    @Column(name = "confidence", nullable = false, precision = 5, scale = 4)
    private BigDecimal confidence;

    @Column(name = "event_time", nullable = false)
    private LocalDateTime eventTime;

    @Column(name = "normalized_status", nullable = false, length = 24)
    private String normalizedStatus = "ALARMED";

    @Column(name = "raw_payload", columnDefinition = "json")
    private String rawPayload;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public void setPolicyId(Long policyId) {
        this.policyId = policyId;
    }

    public void setEventNo(String eventNo) {
        this.eventNo = eventNo;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public void setConfidence(BigDecimal confidence) {
        this.confidence = confidence;
    }

    public void setEventTime(LocalDateTime eventTime) {
        this.eventTime = eventTime;
    }

    public void setNormalizedStatus(String normalizedStatus) {
        this.normalizedStatus = normalizedStatus;
    }

    public void setRawPayload(String rawPayload) {
        this.rawPayload = rawPayload;
    }
}
