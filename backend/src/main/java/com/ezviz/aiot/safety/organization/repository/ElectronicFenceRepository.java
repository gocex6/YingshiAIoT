package com.ezviz.aiot.safety.organization.repository;

import com.ezviz.aiot.safety.organization.entity.ElectronicFenceEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ElectronicFenceRepository extends JpaRepository<ElectronicFenceEntity, Long> {
    List<ElectronicFenceEntity> findByProjectIdAndDeletedAtIsNullOrderByIdAsc(Long projectId);
    Optional<ElectronicFenceEntity> findByIdAndDeletedAtIsNull(Long id);
    boolean existsByProjectIdAndFenceCodeAndDeletedAtIsNull(Long projectId, String fenceCode);
    long countByAreaIdAndDeletedAtIsNull(Long areaId);
}
