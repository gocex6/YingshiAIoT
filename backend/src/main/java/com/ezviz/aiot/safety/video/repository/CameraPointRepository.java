package com.ezviz.aiot.safety.video.repository;

import com.ezviz.aiot.safety.video.entity.CameraPointEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CameraPointRepository extends JpaRepository<CameraPointEntity, Long> {

    Optional<CameraPointEntity> findByIdAndDeletedAtIsNull(Long id);

    List<CameraPointEntity> findByDeviceIdAndDeletedAtIsNull(Long deviceId);

    Optional<CameraPointEntity> findFirstByDeviceIdAndChannelNoAndDeletedAtIsNullOrderByIdAsc(Long deviceId, Integer channelNo);

    long countByAreaIdAndDeletedAtIsNull(Long areaId);

    @Query(value = "SELECT id FROM construction_area WHERE project_id = :projectId AND deleted_at IS NULL ORDER BY id LIMIT 1", nativeQuery = true)
    Optional<Long> findDefaultAreaId(@Param("projectId") Long projectId);

    @Query(value = """
            SELECT
              cp.id AS pointId,
              cp.project_id AS projectId,
              cp.point_name AS pointName,
              d.id AS deviceId,
              d.device_serial AS deviceSerial,
              d.device_name AS deviceName,
              d.device_type AS deviceType,
              cp.channel_no AS channelNo,
              cp.channel_status AS channelStatus,
              a.area_name AS areaName,
              d.online_status AS onlineStatus,
              cp.risk_type AS riskType,
              d.capability_json AS capabilityJson
            FROM camera_point cp
            JOIN ezviz_device d ON d.id = cp.device_id AND d.deleted_at IS NULL
            JOIN construction_area a ON a.id = cp.area_id AND a.deleted_at IS NULL
            WHERE cp.deleted_at IS NULL
              AND cp.status = 'ENABLED'
              AND (:projectId IS NULL OR cp.project_id = :projectId)
            ORDER BY a.id, cp.id
            """, nativeQuery = true)
    List<VideoPointProjection> findVideoPoints(@Param("projectId") Long projectId);

    @Query(value = """
            SELECT
              cp.id AS pointId,
              cp.project_id AS projectId,
              cp.point_name AS pointName,
              d.id AS deviceId,
              d.device_serial AS deviceSerial,
              d.device_name AS deviceName,
              d.device_type AS deviceType,
              cp.channel_no AS channelNo,
              cp.channel_status AS channelStatus,
              a.area_name AS areaName,
              d.online_status AS onlineStatus,
              cp.risk_type AS riskType,
              d.capability_json AS capabilityJson
            FROM camera_point cp
            JOIN ezviz_device d ON d.id = cp.device_id AND d.deleted_at IS NULL
            JOIN construction_area a ON a.id = cp.area_id AND a.deleted_at IS NULL
            WHERE cp.deleted_at IS NULL
              AND cp.id = :pointId
            """, nativeQuery = true)
    Optional<VideoPointProjection> findVideoPoint(@Param("pointId") Long pointId);
}
