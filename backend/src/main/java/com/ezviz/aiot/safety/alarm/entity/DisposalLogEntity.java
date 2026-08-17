package com.ezviz.aiot.safety.alarm.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "disposal_log")
public class DisposalLogEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "task_id", nullable = false)
    private Long taskId;

    @Column(name = "alarm_id", nullable = false)
    private Long alarmId;

    @Column(name = "operator_user_id")
    private Long operatorUserId;

    @Column(name = "action_type", nullable = false, length = 40)
    private String actionType;

    @Column(name = "action_note", length = 500)
    private String actionNote;

    @Column(name = "attachment_json", columnDefinition = "json")
    private String attachmentJson;

    @Column(name = "operated_at", nullable = false)
    private LocalDateTime operatedAt;

    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }

    public void setAlarmId(Long alarmId) {
        this.alarmId = alarmId;
    }

    public void setOperatorUserId(Long operatorUserId) {
        this.operatorUserId = operatorUserId;
    }

    public void setActionType(String actionType) {
        this.actionType = actionType;
    }

    public void setActionNote(String actionNote) {
        this.actionNote = actionNote;
    }

    public void setAttachmentJson(String attachmentJson) {
        this.attachmentJson = attachmentJson;
    }

    public void setOperatedAt(LocalDateTime operatedAt) {
        this.operatedAt = operatedAt;
    }
}
