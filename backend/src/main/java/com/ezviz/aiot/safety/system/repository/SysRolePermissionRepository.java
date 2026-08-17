package com.ezviz.aiot.safety.system.repository;

import com.ezviz.aiot.safety.system.entity.SysRolePermissionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SysRolePermissionRepository extends JpaRepository<SysRolePermissionEntity, Long> {
    @Modifying
    @Query(value = "DELETE FROM sys_role_permission WHERE role_id = :roleId", nativeQuery = true)
    void deleteByRoleId(@Param("roleId") Long roleId);
}
