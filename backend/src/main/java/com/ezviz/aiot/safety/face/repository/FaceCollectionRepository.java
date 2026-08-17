package com.ezviz.aiot.safety.face.repository;

import com.ezviz.aiot.safety.face.entity.FaceCollectionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FaceCollectionRepository extends JpaRepository<FaceCollectionEntity, Long> {
    Optional<FaceCollectionEntity> findByCollectionIdAndDeletedAtIsNull(String collectionId);
    Optional<FaceCollectionEntity> findByProjectIdAndDeletedAtIsNull(Long projectId);
}
