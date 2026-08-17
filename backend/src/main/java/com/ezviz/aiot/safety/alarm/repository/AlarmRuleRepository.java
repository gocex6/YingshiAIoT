package com.ezviz.aiot.safety.alarm.repository;

import com.ezviz.aiot.safety.alarm.entity.AlarmRuleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface AlarmRuleRepository extends JpaRepository<AlarmRuleEntity, Long> {

    @Query(value = """
            SELECT id AS id, alarm_level AS alarmLevel
            FROM alarm_rule
            WHERE project_id = :projectId
              AND event_type = :eventType
              AND status = 'ENABLED'
              AND deleted_at IS NULL
            ORDER BY id
            LIMIT 1
            """, nativeQuery = true)
    Optional<AlarmRuleProjection> findEnabledRule(@Param("projectId") Long projectId, @Param("eventType") String eventType);
}
