package com.ezviz.aiot.safety.video.repository;

import com.ezviz.aiot.safety.video.entity.PtzPresetEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface PtzPresetRepository extends JpaRepository<PtzPresetEntity, Long> {
    List<PtzPresetEntity> findByPointIdAndDeletedAtIsNullOrderByPresetIndexAsc(Long pointId);
    Optional<PtzPresetEntity> findByPointIdAndPresetIndexAndDeletedAtIsNull(Long pointId, Integer presetIndex);
}
