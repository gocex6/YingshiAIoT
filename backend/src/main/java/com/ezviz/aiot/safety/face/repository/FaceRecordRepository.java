package com.ezviz.aiot.safety.face.repository;

import com.ezviz.aiot.safety.face.entity.FaceRecordEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FaceRecordRepository extends JpaRepository<FaceRecordEntity, Long> {
    Optional<FaceRecordEntity> findByFaceIdAndDeletedAtIsNull(String faceId);
    Optional<FaceRecordEntity> findByPersonnelIdAndDeletedAtIsNull(Long personnelId);
    List<FaceRecordEntity> findByCollectionIdAndDeletedAtIsNull(String collectionId);
}
