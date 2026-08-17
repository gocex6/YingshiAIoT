package com.ezviz.aiot.safety.organization.repository;

import com.ezviz.aiot.safety.organization.entity.PersonnelEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PersonnelRepository extends JpaRepository<PersonnelEntity, Long> {
    List<PersonnelEntity> findByProjectIdAndDeletedAtIsNullOrderByIdAsc(Long projectId);
    Optional<PersonnelEntity> findByIdAndDeletedAtIsNull(Long id);
    boolean existsByProjectIdAndPersonnelNoAndDeletedAtIsNull(Long projectId, String personnelNo);
    long countByTeamIdAndStatusAndDeletedAtIsNull(Long teamId, String status);
}
