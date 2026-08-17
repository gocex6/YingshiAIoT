package com.ezviz.aiot.safety.alarm.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "disposal_task")
public class DisposalTaskEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "project_id", nullable = false)
    private Long projectId;

    @Column(name = "alarm_id", nullable = false)
    private Long alarmId;

    @Column(name = "assigned_team_id")
    private Long assignedTeamId;

    @Column(name = "assignee_user_id")
    private Long assigneeUserId;

    @Column(name = "task_no", nullable = false, length = 80)
    private String taskNo;

    @Column(name = "task_title", nullable = false, length = 160)
    private String taskTitle;

    @Column(name = "task_status", nullable = false, length = 24)
    private String taskStatus = "PENDING_CONFIRM";

    @Column(name = "due_at")
    private LocalDateTime dueAt;

    @Column(name = "finished_at")
    private LocalDateTime finishedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    public Long getId() {
        return id;
    }

    public Long getProjectId() {
        return projectId;
    }

    public Long getAlarmId() {
        return alarmId;
    }

    public Long getAssignedTeamId() {
        return assignedTeamId;
    }

    public Long getAssigneeUserId() {
        return assigneeUserId;
    }

    public String getTaskNo() {
        return taskNo;
    }

    public String getTaskTitle() {
        return taskTitle;
    }

    public String getTaskStatus() {
        return taskStatus;
    }

    public LocalDateTime getDueAt() {
        return dueAt;
    }

    public LocalDateTime getFinishedAt() {
        return finishedAt;
    }

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public void setAlarmId(Long alarmId) {
        this.alarmId = alarmId;
    }

    public void setAssignedTeamId(Long assignedTeamId) {
        this.assignedTeamId = assignedTeamId;
    }

    public void setAssigneeUserId(Long assigneeUserId) {
        this.assigneeUserId = assigneeUserId;
    }

    public void setTaskNo(String taskNo) {
        this.taskNo = taskNo;
    }

    public void setTaskTitle(String taskTitle) {
        this.taskTitle = taskTitle;
    }

    public void setTaskStatus(String taskStatus) {
        this.taskStatus = taskStatus;
    }

    public void setDueAt(LocalDateTime dueAt) {
        this.dueAt = dueAt;
    }

    public void setFinishedAt(LocalDateTime finishedAt) {
        this.finishedAt = finishedAt;
    }
}
