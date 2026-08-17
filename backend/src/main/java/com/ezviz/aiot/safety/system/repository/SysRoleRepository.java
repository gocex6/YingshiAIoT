package com.ezviz.aiot.safety.system.repository;

import com.ezviz.aiot.safety.system.entity.SysRoleEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SysRoleRepository extends JpaRepository<SysRoleEntity, Long> {
    List<SysRoleEntity> findByDeletedAtIsNullOrderByIdAsc();
    Optional<SysRoleEntity> findByIdAndDeletedAtIsNull(Long id);
    List<SysRoleEntity> findByRoleCodeInAndDeletedAtIsNull(List<String> roleCodes);
}
