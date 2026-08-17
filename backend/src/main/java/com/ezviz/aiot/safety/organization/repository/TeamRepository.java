package com.ezviz.aiot.safety.organization.repository;

import com.ezviz.aiot.safety.organization.entity.TeamEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TeamRepository extends JpaRepository<TeamEntity, Long> {
    List<TeamEntity> findByProjectIdAndDeletedAtIsNullOrderByIdAsc(Long projectId);
    Optional<TeamEntity> findByIdAndDeletedAtIsNull(Long id);
    boolean existsByProjectIdAndTeamCodeAndDeletedAtIsNull(Long projectId, String teamCode);
}
