package com.ezviz.aiot.safety.notification.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "notification_message")
public class NotificationMessageEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "project_id", nullable = false)
    private Long projectId;
    @Column(name = "alarm_id")
    private Long alarmId;
    @Column(name = "receiver_user_id")
    private Long receiverUserId;
    @Column(name = "channel", nullable = false, length = 24)
    private String channel;
    @Column(name = "title", nullable = false, length = 160)
    private String title;
    @Column(name = "content", nullable = false, length = 1000)
    private String content;
    @Column(name = "send_status", nullable = false, length = 24)
    private String sendStatus = "PENDING";
    @Column(name = "failure_reason", length = 255)
    private String failureReason;
    @Column(name = "sent_at")
    private LocalDateTime sentAt;
    @Column(name = "read_at")
    private LocalDateTime readAt;
    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    public Long getId() { return id; }
    public Long getProjectId() { return projectId; }
    public Long getAlarmId() { return alarmId; }
    public Long getReceiverUserId() { return receiverUserId; }
    public String getChannel() { return channel; }
    public String getTitle() { return title; }
    public String getContent() { return content; }
    public String getSendStatus() { return sendStatus; }
    public String getFailureReason() { return failureReason; }
    public LocalDateTime getSentAt() { return sentAt; }
    public LocalDateTime getReadAt() { return readAt; }
    public LocalDateTime getDeletedAt() { return deletedAt; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }
    public void setAlarmId(Long alarmId) { this.alarmId = alarmId; }
    public void setReceiverUserId(Long receiverUserId) { this.receiverUserId = receiverUserId; }
    public void setChannel(String channel) { this.channel = channel; }
    public void setTitle(String title) { this.title = title; }
    public void setContent(String content) { this.content = content; }
    public void setSendStatus(String sendStatus) { this.sendStatus = sendStatus; }
    public void setFailureReason(String failureReason) { this.failureReason = failureReason; }
    public void setSentAt(LocalDateTime sentAt) { this.sentAt = sentAt; }
    public void setReadAt(LocalDateTime readAt) { this.readAt = readAt; }
    public void setDeletedAt(LocalDateTime deletedAt) { this.deletedAt = deletedAt; }
}
