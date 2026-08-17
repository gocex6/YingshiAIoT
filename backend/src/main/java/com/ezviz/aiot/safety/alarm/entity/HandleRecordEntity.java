package com.ezviz.aiot.safety.alarm.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "handle_records")
public class HandleRecordEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "alarm_id", nullable = false)
    private Long alarmId;

    @Column(name = "task_id")
    private Long taskId;

    @Column(name = "action_type", nullable = false, length = 40)
    private String actionType;

    @Column(name = "from_status", length = 24)
    private String fromStatus;

    @Column(name = "to_status", length = 24)
    private String toStatus;

    @Column(name = "operator_user_id")
    private Long operatorUserId;

    @Column(name = "handle_note", length = 500)
    private String handleNote;

    @Column(name = "attachment_json", columnDefinition = "json")
    private String attachmentJson;

    @Column(name = "handled_at", nullable = false)
    private LocalDateTime handledAt;

    public void setAlarmId(Long alarmId) {
        this.alarmId = alarmId;
    }

    public void setTaskId(Long taskId) {
        this.taskId = taskId;
    }

    public void setActionType(String actionType) {
        this.actionType = actionType;
    }

    public void setFromStatus(String fromStatus) {
        this.fromStatus = fromStatus;
    }

    public void setToStatus(String toStatus) {
        this.toStatus = toStatus;
    }

    public void setOperatorUserId(Long operatorUserId) {
        this.operatorUserId = operatorUserId;
    }

    public void setHandleNote(String handleNote) {
        this.handleNote = handleNote;
    }

    public void setAttachmentJson(String attachmentJson) {
        this.attachmentJson = attachmentJson;
    }

    public void setHandledAt(LocalDateTime handledAt) {
        this.handledAt = handledAt;
    }
}
