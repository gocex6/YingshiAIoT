package com.ezviz.aiot.safety.video.repository;

import com.ezviz.aiot.safety.video.entity.VideoPlaybackRecordEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface VideoPlaybackRecordRepository extends JpaRepository<VideoPlaybackRecordEntity, Long> {

    @Query(value = """
            SELECT
              r.id AS id,
              r.point_id AS pointId,
              cp.point_name AS pointName,
              d.device_name AS deviceName,
              d.device_serial AS deviceSerial,
              r.record_type AS recordType,
              r.started_at AS startedAt,
              r.ended_at AS endedAt,
              r.playback_url AS playbackUrl
            FROM video_playback_record r
            JOIN ezviz_device d ON d.id = r.device_id
            LEFT JOIN camera_point cp ON cp.id = r.point_id
            WHERE r.deleted_at IS NULL
              AND (:projectId IS NULL OR r.project_id = :projectId)
              AND (:pointId IS NULL OR r.point_id = :pointId)
            ORDER BY r.created_at DESC, r.id DESC
            LIMIT 50
            """, nativeQuery = true)
    List<PlaybackRecordProjection> findRecentRecords(@Param("projectId") Long projectId, @Param("pointId") Long pointId);
}
