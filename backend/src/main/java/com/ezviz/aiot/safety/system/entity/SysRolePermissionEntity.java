package com.ezviz.aiot.safety.system.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "sys_role_permission")
public class SysRolePermissionEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "role_id", nullable = false)
    private Long roleId;
    @Column(name = "permission_id", nullable = false)
    private Long permissionId;

    public void setRoleId(Long roleId) { this.roleId = roleId; }
    public void setPermissionId(Long permissionId) { this.permissionId = permissionId; }
}
