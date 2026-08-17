package com.ezviz.aiot.safety.device.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "ezviz_channel")
public class EzvizChannelEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "device_id", nullable = false)
    private Long deviceId;

    @Column(name = "channel_no", nullable = false)
    private Integer channelNo;

    @Column(name = "channel_name", length = 120)
    private String channelName;

    @Column(name = "channel_status", nullable = false, length = 24)
    private String channelStatus = "UNKNOWN";

    @Column(name = "external_channel_id", length = 120)
    private String externalChannelId;

    @Column(name = "ptz_capable", nullable = false)
    private Boolean ptzCapable = false;

    @Column(name = "encrypt_capable", nullable = false)
    private Boolean encryptCapable = false;

    @Column(name = "capture_capable", nullable = false)
    private Boolean captureCapable = false;

    @Column(name = "last_sync_at")
    private LocalDateTime lastSyncAt;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getDeviceId() { return deviceId; }
    public void setDeviceId(Long deviceId) { this.deviceId = deviceId; }
    public Integer getChannelNo() { return channelNo; }
    public void setChannelNo(Integer channelNo) { this.channelNo = channelNo; }
    public String getChannelName() { return channelName; }
    public void setChannelName(String channelName) { this.channelName = channelName; }
    public String getChannelStatus() { return channelStatus; }
    public void setChannelStatus(String channelStatus) { this.channelStatus = channelStatus; }
    public String getExternalChannelId() { return externalChannelId; }
    public void setExternalChannelId(String externalChannelId) { this.externalChannelId = externalChannelId; }
    public Boolean getPtzCapable() { return ptzCapable; }
    public void setPtzCapable(Boolean ptzCapable) { this.ptzCapable = ptzCapable; }
    public Boolean getEncryptCapable() { return encryptCapable; }
    public void setEncryptCapable(Boolean encryptCapable) { this.encryptCapable = encryptCapable; }
    public Boolean getCaptureCapable() { return captureCapable; }
    public void setCaptureCapable(Boolean captureCapable) { this.captureCapable = captureCapable; }
    public LocalDateTime getLastSyncAt() { return lastSyncAt; }
    public void setLastSyncAt(LocalDateTime lastSyncAt) { this.lastSyncAt = lastSyncAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public LocalDateTime getDeletedAt() { return deletedAt; }
    public void setDeletedAt(LocalDateTime deletedAt) { this.deletedAt = deletedAt; }
}
