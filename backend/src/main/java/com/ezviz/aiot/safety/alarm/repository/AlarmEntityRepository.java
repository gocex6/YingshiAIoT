package com.ezviz.aiot.safety.alarm.repository;

import com.ezviz.aiot.safety.alarm.entity.AlarmEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface AlarmEntityRepository extends JpaRepository<AlarmEntity, Long> {

    Optional<AlarmEntity> findByIdAndDeletedAtIsNull(Long id);

    @Query(value = """
            SELECT
              a.id AS id,
              a.alarm_no AS alarmNo,
              a.occurred_at AS occurredAt,
              d.id AS deviceId,
              d.device_name AS deviceName,
              d.device_serial AS deviceSerial,
              COALESCE(cp.install_location, ca.area_name) AS location,
              ca.area_name AS areaName,
              a.alarm_type AS alarmType,
              a.alarm_level AS alarmLevel,
              a.alarm_status AS alarmStatus
            FROM alarm a
            JOIN ezviz_device d ON d.id = a.device_id
            JOIN construction_area ca ON ca.id = a.area_id
            LEFT JOIN camera_point cp ON cp.id = a.point_id
            WHERE a.deleted_at IS NULL
              AND (:projectId IS NULL OR a.project_id = :projectId)
              AND (:status IS NULL OR a.alarm_status = :status)
              AND (:deviceId IS NULL OR a.device_id = :deviceId)
              AND (:startTime IS NULL OR a.occurred_at >= :startTime)
              AND (:endTime IS NULL OR a.occurred_at <= :endTime)
            ORDER BY a.occurred_at DESC, a.id DESC
            LIMIT :size OFFSET :offset
            """, nativeQuery = true)
    List<AlarmListProjection> findAlarmPage(
            @Param("projectId") Long projectId,
            @Param("status") String status,
            @Param("deviceId") Long deviceId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            @Param("size") int size,
            @Param("offset") int offset
    );

    @Query(value = """
            SELECT COUNT(1)
            FROM alarm a
            WHERE a.deleted_at IS NULL
              AND (:projectId IS NULL OR a.project_id = :projectId)
              AND (:status IS NULL OR a.alarm_status = :status)
              AND (:deviceId IS NULL OR a.device_id = :deviceId)
              AND (:startTime IS NULL OR a.occurred_at >= :startTime)
              AND (:endTime IS NULL OR a.occurred_at <= :endTime)
            """, nativeQuery = true)
    long countAlarms(
            @Param("projectId") Long projectId,
            @Param("status") String status,
            @Param("deviceId") Long deviceId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );

    @Query(value = """
            SELECT
              a.id AS id,
              a.alarm_no AS alarmNo,
              a.alarm_title AS alarmTitle,
              a.alarm_type AS alarmType,
              a.alarm_level AS alarmLevel,
              a.alarm_status AS alarmStatus,
              a.occurred_at AS occurredAt,
              d.id AS deviceId,
              d.device_name AS deviceName,
              d.device_serial AS deviceSerial,
              cp.id AS pointId,
              cp.point_name AS pointName,
              COALESCE(cp.install_location, ca.area_name) AS location,
              ca.area_name AS areaName,
              ae.confidence AS confidence,
              raw.raw_payload AS rawPayload
            FROM alarm a
            JOIN ezviz_device d ON d.id = a.device_id
            JOIN construction_area ca ON ca.id = a.area_id
            LEFT JOIN camera_point cp ON cp.id = a.point_id
            LEFT JOIN ai_event ae ON ae.id = a.event_id
            LEFT JOIN alarm_events raw ON raw.alarm_id = a.id AND raw.deleted_at IS NULL
            WHERE a.id = :id
              AND a.deleted_at IS NULL
            """, nativeQuery = true)
    Optional<AlarmDetailProjection> findAlarmDetail(@Param("id") Long id);

    @Query(value = """
            SELECT
              ev.id AS id,
              ev.evidence_type AS evidenceType,
              ev.evidence_url AS evidenceUrl,
              ev.thumbnail_url AS thumbnailUrl,
              ev.bbox_json AS bboxJson,
              ev.source AS source
            FROM alarm a
            JOIN event_evidence ev ON ev.event_id = a.event_id AND ev.deleted_at IS NULL
            WHERE a.id = :alarmId
            ORDER BY ev.id
            """, nativeQuery = true)
    List<AlarmEvidenceProjection> findEvidences(@Param("alarmId") Long alarmId);

    @Query(value = """
            SELECT
              dl.id AS id,
              dl.action_type AS actionType,
              dl.action_note AS actionNote,
              dl.attachment_json AS attachmentJson,
              dl.operated_at AS operatedAt,
              su.display_name AS operatorName
            FROM disposal_log dl
            LEFT JOIN sys_user su ON su.id = dl.operator_user_id
            WHERE dl.alarm_id = :alarmId
              AND dl.deleted_at IS NULL
            ORDER BY dl.operated_at, dl.id
            """, nativeQuery = true)
    List<DisposalLogProjection> findDisposalLogs(@Param("alarmId") Long alarmId);
}
