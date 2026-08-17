package com.ezviz.aiot.safety.organization.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "electronic_fence")
public class ElectronicFenceEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "project_id", nullable = false)
    private Long projectId;
    @Column(name = "area_id", nullable = false)
    private Long areaId;
    @Column(name = "fence_code", nullable = false, length = 64)
    private String fenceCode;
    @Column(name = "fence_name", nullable = false, length = 120)
    private String fenceName;
    @Column(name = "risk_type", nullable = false, length = 40)
    private String riskType;
    @Column(name = "geometry_json", nullable = false, columnDefinition = "json")
    private String geometryJson;
    @Column(name = "status", nullable = false, length = 24)
    private String status = "ENABLED";
    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    public Long getId() { return id; }
    public Long getProjectId() { return projectId; }
    public Long getAreaId() { return areaId; }
    public String getFenceCode() { return fenceCode; }
    public String getFenceName() { return fenceName; }
    public String getRiskType() { return riskType; }
    public String getGeometryJson() { return geometryJson; }
    public String getStatus() { return status; }
    public LocalDateTime getDeletedAt() { return deletedAt; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }
    public void setAreaId(Long areaId) { this.areaId = areaId; }
    public void setFenceCode(String fenceCode) { this.fenceCode = fenceCode; }
    public void setFenceName(String fenceName) { this.fenceName = fenceName; }
    public void setRiskType(String riskType) { this.riskType = riskType; }
    public void setGeometryJson(String geometryJson) { this.geometryJson = geometryJson; }
    public void setStatus(String status) { this.status = status; }
    public void setDeletedAt(LocalDateTime deletedAt) { this.deletedAt = deletedAt; }
}
