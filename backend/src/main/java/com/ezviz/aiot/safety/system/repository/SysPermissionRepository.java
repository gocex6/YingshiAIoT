package com.ezviz.aiot.safety.system.repository;

import com.ezviz.aiot.safety.system.entity.SysPermissionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SysPermissionRepository extends JpaRepository<SysPermissionEntity, Long> {
    List<SysPermissionEntity> findByDeletedAtIsNullOrderByPermissionCodeAsc();
    List<SysPermissionEntity> findByPermissionCodeInAndDeletedAtIsNull(List<String> permissionCodes);

    @Query(value = """
            SELECT p.permission_code
            FROM sys_role_permission rp
            JOIN sys_permission p ON p.id = rp.permission_id AND p.deleted_at IS NULL
            WHERE rp.role_id = :roleId
            ORDER BY p.permission_code
            """, nativeQuery = true)
    List<String> findPermissionCodesByRoleId(@Param("roleId") Long roleId);
}
