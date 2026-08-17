package com.ezviz.aiot.safety.ezviz.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "ezviz_alarm_type_mapping")
public class EzvizAlarmTypeMappingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "external_type", nullable = false, unique = true, length = 120)
    private String externalType;

    @Column(name = "external_name", nullable = false, length = 120)
    private String externalName;

    @Column(name = "mapped_event_type", nullable = false, length = 40)
    private String mappedEventType;

    @Column(name = "alarm_level", nullable = false, length = 24)
    private String alarmLevel;

    @Column(name = "enabled", nullable = false)
    private Boolean enabled = true;

    @Column(name = "source_version", length = 80)
    private String sourceVersion;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    public Long getId() {
        return id;
    }

    public String getExternalType() {
        return externalType;
    }

    public void setExternalType(String externalType) {
        this.externalType = externalType;
    }

    public String getExternalName() {
        return externalName;
    }

    public void setExternalName(String externalName) {
        this.externalName = externalName;
    }

    public String getMappedEventType() {
        return mappedEventType;
    }

    public void setMappedEventType(String mappedEventType) {
        this.mappedEventType = mappedEventType;
    }

    public String getAlarmLevel() {
        return alarmLevel;
    }

    public void setAlarmLevel(String alarmLevel) {
        this.alarmLevel = alarmLevel;
    }

    public Boolean getEnabled() {
        return enabled;
    }

    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    public String getSourceVersion() {
        return sourceVersion;
    }

    public void setSourceVersion(String sourceVersion) {
        this.sourceVersion = sourceVersion;
    }

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }
}
