package com.ezviz.aiot.safety.rule.repository;

import com.ezviz.aiot.safety.rule.entity.AiPolicyEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AiPolicyRepository extends JpaRepository<AiPolicyEntity, Long> {

    Optional<AiPolicyEntity> findByIdAndDeletedAtIsNull(Long id);

    @Query(value = """
            SELECT
              p.id AS id,
              p.policy_code AS policyCode,
              p.policy_name AS policyName,
              p.detect_type AS detectType,
              p.threshold AS threshold,
              p.alarm_level AS alarmLevel,
              p.cooldown_seconds AS cooldownSeconds,
              p.status AS status,
              b.target_type AS targetType,
              b.target_id AS targetId,
              CASE
                WHEN b.target_type = 'DEVICE' THEN d.device_name
                WHEN b.target_type = 'AREA' THEN a.area_name
                ELSE NULL
              END AS targetName
            FROM ai_policy p
            LEFT JOIN ai_rule_bindings b ON b.policy_id = p.id AND b.deleted_at IS NULL
            LEFT JOIN ezviz_device d ON b.target_type = 'DEVICE' AND d.id = b.target_id
            LEFT JOIN construction_area a ON b.target_type = 'AREA' AND a.id = b.target_id
            WHERE p.deleted_at IS NULL
              AND (:projectId IS NULL OR p.project_id = :projectId)
            ORDER BY p.id DESC
            """, nativeQuery = true)
    List<AiRuleProjection> findRuleList(@Param("projectId") Long projectId);

    @Query(value = "SELECT COUNT(1) FROM ezviz_device WHERE id = :id AND project_id = :projectId AND deleted_at IS NULL", nativeQuery = true)
    long countDevice(@Param("projectId") Long projectId, @Param("id") Long id);

    @Query(value = "SELECT COUNT(1) FROM construction_area WHERE id = :id AND project_id = :projectId AND deleted_at IS NULL", nativeQuery = true)
    long countArea(@Param("projectId") Long projectId, @Param("id") Long id);
}
