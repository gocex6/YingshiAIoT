package com.ezviz.aiot.safety.organization.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "personnel")
public class PersonnelEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "project_id", nullable = false)
    private Long projectId;
    @Column(name = "team_id")
    private Long teamId;
    @Column(name = "user_id")
    private Long userId;
    @Column(name = "personnel_no", nullable = false, length = 64)
    private String personnelNo;
    @Column(name = "name", nullable = false, length = 80)
    private String name;
    @Column(name = "phone", length = 32)
    private String phone;
    @Column(name = "role_type", nullable = false, length = 40)
    private String roleType;
    @Column(name = "certificate_no", length = 80)
    private String certificateNo;
    @Column(name = "status", nullable = false, length = 24)
    private String status = "ACTIVE";
    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    public Long getId() { return id; }
    public Long getProjectId() { return projectId; }
    public Long getTeamId() { return teamId; }
    public Long getUserId() { return userId; }
    public String getPersonnelNo() { return personnelNo; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public String getRoleType() { return roleType; }
    public String getCertificateNo() { return certificateNo; }
    public String getStatus() { return status; }
    public LocalDateTime getDeletedAt() { return deletedAt; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }
    public void setTeamId(Long teamId) { this.teamId = teamId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public void setPersonnelNo(String personnelNo) { this.personnelNo = personnelNo; }
    public void setName(String name) { this.name = name; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setRoleType(String roleType) { this.roleType = roleType; }
    public void setCertificateNo(String certificateNo) { this.certificateNo = certificateNo; }
    public void setStatus(String status) { this.status = status; }
    public void setDeletedAt(LocalDateTime deletedAt) { this.deletedAt = deletedAt; }
}
