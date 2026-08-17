package com.ezviz.aiot.safety.aidetection.repository;

import com.ezviz.aiot.safety.aidetection.entity.AiDetectionRecordEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AiDetectionRecordRepository extends JpaRepository<AiDetectionRecordEntity, Long> {

    Page<AiDetectionRecordEntity> findByDetectionTypeOrderByDetectedAtDesc(String detectionType, Pageable pageable);

    Page<AiDetectionRecordEntity> findByProjectIdOrderByDetectedAtDesc(Long projectId, Pageable pageable);

    Page<AiDetectionRecordEntity> findByDetectionTypeAndProjectIdOrderByDetectedAtDesc(
            String detectionType, Long projectId, Pageable pageable);

    List<AiDetectionRecordEntity> findByDeviceSerialOrderByDetectedAtDesc(String deviceSerial);

    Page<AiDetectionRecordEntity> findAllByOrderByDetectedAtDesc(Pageable pageable);
}
