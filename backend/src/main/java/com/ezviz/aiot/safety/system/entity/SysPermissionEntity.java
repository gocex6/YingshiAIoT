package com.ezviz.aiot.safety.system.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "sys_permission")
public class SysPermissionEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "permission_code", nullable = false, length = 100)
    private String permissionCode;
    @Column(name = "permission_name", nullable = false, length = 100)
    private String permissionName;
    @Column(name = "resource_type", nullable = false, length = 32)
    private String resourceType;
    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    public Long getId() { return id; }
    public String getPermissionCode() { return permissionCode; }
    public String getPermissionName() { return permissionName; }
    public String getResourceType() { return resourceType; }
    public LocalDateTime getDeletedAt() { return deletedAt; }
}
