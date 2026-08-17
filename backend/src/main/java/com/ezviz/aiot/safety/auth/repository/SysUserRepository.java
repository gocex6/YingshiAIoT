package com.ezviz.aiot.safety.auth.repository;

import com.ezviz.aiot.safety.auth.entity.SysUserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SysUserRepository extends JpaRepository<SysUserEntity, Long> {

    Optional<SysUserEntity> findByUsernameAndDeletedAtIsNull(String username);

    Optional<SysUserEntity> findByIdAndDeletedAtIsNull(Long id);

    List<SysUserEntity> findByDeletedAtIsNullOrderByIdAsc();

    @Query(value = """
            SELECT r.role_code
            FROM sys_user_role ur
            JOIN sys_role r ON r.id = ur.role_id AND r.deleted_at IS NULL
            WHERE ur.user_id = :userId
            ORDER BY r.id
            """, nativeQuery = true)
    List<String> findRoleCodes(@Param("userId") Long userId);

    @Query(value = """
            SELECT r.role_name
            FROM sys_user_role ur
            JOIN sys_role r ON r.id = ur.role_id AND r.deleted_at IS NULL
            WHERE ur.user_id = :userId
            ORDER BY r.id
            """, nativeQuery = true)
    List<String> findRoleNames(@Param("userId") Long userId);

    @Query(value = """
            SELECT su.id
            FROM sys_user su
            JOIN sys_user_role ur ON ur.user_id = su.id
            JOIN sys_role r ON r.id = ur.role_id AND r.deleted_at IS NULL
            WHERE su.deleted_at IS NULL
              AND su.status = 'ENABLED'
              AND r.role_code = :roleCode
            ORDER BY su.id
            """, nativeQuery = true)
    List<Long> findEnabledUserIdsByRoleCode(@Param("roleCode") String roleCode);

    @Query(value = """
            SELECT DISTINCT p.permission_code
            FROM sys_user_role ur
            JOIN sys_role_permission rp ON rp.role_id = ur.role_id
            JOIN sys_permission p ON p.id = rp.permission_id AND p.deleted_at IS NULL
            WHERE ur.user_id = :userId
            ORDER BY p.permission_code
            """, nativeQuery = true)
    List<String> findPermissionCodes(@Param("userId") Long userId);
}
