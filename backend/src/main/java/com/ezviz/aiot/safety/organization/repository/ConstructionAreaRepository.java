package com.ezviz.aiot.safety.organization.repository;

import com.ezviz.aiot.safety.organization.entity.ConstructionAreaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ConstructionAreaRepository extends JpaRepository<ConstructionAreaEntity, Long> {
    List<ConstructionAreaEntity> findByProjectIdAndDeletedAtIsNullOrderByIdAsc(Long projectId);
    List<ConstructionAreaEntity> findByProjectIdAndStatusAndDeletedAtIsNullOrderByIdAsc(Long projectId, String status);
    Optional<ConstructionAreaEntity> findByIdAndDeletedAtIsNull(Long id);
    boolean existsByProjectIdAndAreaCodeAndDeletedAtIsNull(Long projectId, String areaCode);
    long countByParentIdAndDeletedAtIsNull(Long parentId);
}
