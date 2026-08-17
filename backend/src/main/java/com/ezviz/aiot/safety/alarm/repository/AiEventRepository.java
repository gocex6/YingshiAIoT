package com.ezviz.aiot.safety.alarm.repository;

import com.ezviz.aiot.safety.alarm.entity.AiEventEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AiEventRepository extends JpaRepository<AiEventEntity, Long> {

    @Query(value = """
            SELECT
              e.id AS id,
              e.event_no AS eventNo,
              e.event_type AS eventType,
              e.confidence AS confidence,
              e.event_time AS eventTime,
              e.normalized_status AS normalizedStatus,
              d.device_name AS deviceName,
              d.device_serial AS deviceSerial,
              cp.point_name AS pointName,
              a.area_name AS areaName
            FROM ai_event e
            JOIN ezviz_device d ON d.id = e.device_id
            LEFT JOIN camera_point cp ON cp.id = e.point_id
            LEFT JOIN construction_area a ON a.id = e.area_id
            WHERE (:projectId IS NULL OR e.project_id = :projectId)
              AND (:eventType IS NULL OR e.event_type = :eventType)
            ORDER BY e.event_time DESC
            LIMIT :size
            """, nativeQuery = true)
    List<AiEventListProjection> findRecentEvents(@Param("projectId") Long projectId, @Param("eventType") String eventType, @Param("size") int size);
}
