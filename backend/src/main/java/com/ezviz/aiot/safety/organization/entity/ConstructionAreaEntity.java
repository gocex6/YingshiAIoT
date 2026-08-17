package com.ezviz.aiot.safety.organization.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "construction_area")
public class ConstructionAreaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "project_id", nullable = false)
    private Long projectId;

    @Column(name = "parent_id")
    private Long parentId;

    @Column(name = "area_code", nullable = false, length = 64)
    private String areaCode;

    @Column(name = "area_name", nullable = false, length = 120)
    private String areaName;

    @Column(name = "risk_level", nullable = false, length = 24)
    private String riskLevel;

    @Column(name = "description", length = 255)
    private String description;

    @Column(name = "status", nullable = false, length = 24)
    private String status = "ENABLED";

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    public Long getId() { return id; }
    public Long getProjectId() { return projectId; }
    public Long getParentId() { return parentId; }
    public String getAreaCode() { return areaCode; }
    public String getAreaName() { return areaName; }
    public String getRiskLevel() { return riskLevel; }
    public String getDescription() { return description; }
    public String getStatus() { return status; }
    public LocalDateTime getDeletedAt() { return deletedAt; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }
    public void setParentId(Long parentId) { this.parentId = parentId; }
    public void setAreaCode(String areaCode) { this.areaCode = areaCode; }
    public void setAreaName(String areaName) { this.areaName = areaName; }
    public void setRiskLevel(String riskLevel) { this.riskLevel = riskLevel; }
    public void setDescription(String description) { this.description = description; }
    public void setStatus(String status) { this.status = status; }
    public void setDeletedAt(LocalDateTime deletedAt) { this.deletedAt = deletedAt; }
}
