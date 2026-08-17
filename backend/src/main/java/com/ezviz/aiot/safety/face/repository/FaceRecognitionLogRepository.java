package com.ezviz.aiot.safety.face.repository;

import com.ezviz.aiot.safety.face.entity.FaceRecognitionLogEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface FaceRecognitionLogRepository extends JpaRepository<FaceRecognitionLogEntity, Long> {

    Page<FaceRecognitionLogEntity> findByProjectIdOrderByCreatedAtDesc(Long projectId, Pageable pageable);

    @Query("SELECT COUNT(f) FROM FaceRecognitionLogEntity f WHERE f.projectId = :projectId")
    long countByProjectId(@Param("projectId") Long projectId);

    @Query("SELECT COUNT(f) FROM FaceRecognitionLogEntity f WHERE f.projectId = :projectId AND f.adminJudgment = :judgment")
    long countByProjectIdAndJudgment(@Param("projectId") Long projectId, @Param("judgment") String judgment);

    @Query("SELECT COUNT(f) FROM FaceRecognitionLogEntity f WHERE f.projectId = :projectId AND f.similarity >= :threshold AND f.adminJudgment = 'CORRECT'")
    long countCorrectAboveThreshold(@Param("projectId") Long projectId, @Param("threshold") java.math.BigDecimal threshold);
}
