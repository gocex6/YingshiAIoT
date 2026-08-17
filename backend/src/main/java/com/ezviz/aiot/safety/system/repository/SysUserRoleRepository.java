package com.ezviz.aiot.safety.system.repository;

import com.ezviz.aiot.safety.system.entity.SysUserRoleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SysUserRoleRepository extends JpaRepository<SysUserRoleEntity, Long> {
    @Modifying
    @Query(value = "DELETE FROM sys_user_role WHERE user_id = :userId", nativeQuery = true)
    void deleteByUserId(@Param("userId") Long userId);
}
