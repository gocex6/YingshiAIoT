package com.ezviz.aiot.safety.organization.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "team")
public class TeamEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "project_id", nullable = false)
    private Long projectId;
    @Column(name = "team_code", nullable = false, length = 64)
    private String teamCode;
    @Column(name = "team_name", nullable = false, length = 120)
    private String teamName;
    @Column(name = "leader_name", length = 80)
    private String leaderName;
    @Column(name = "leader_phone", length = 32)
    private String leaderPhone;
    @Column(name = "status", nullable = false, length = 24)
    private String status = "ACTIVE";
    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    public Long getId() { return id; }
    public Long getProjectId() { return projectId; }
    public String getTeamCode() { return teamCode; }
    public String getTeamName() { return teamName; }
    public String getLeaderName() { return leaderName; }
    public String getLeaderPhone() { return leaderPhone; }
    public String getStatus() { return status; }
    public LocalDateTime getDeletedAt() { return deletedAt; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }
    public void setTeamCode(String teamCode) { this.teamCode = teamCode; }
    public void setTeamName(String teamName) { this.teamName = teamName; }
    public void setLeaderName(String leaderName) { this.leaderName = leaderName; }
    public void setLeaderPhone(String leaderPhone) { this.leaderPhone = leaderPhone; }
    public void setStatus(String status) { this.status = status; }
    public void setDeletedAt(LocalDateTime deletedAt) { this.deletedAt = deletedAt; }
}
