package com.ezviz.aiot.safety.device.repository;

import com.ezviz.aiot.safety.device.entity.EzvizChannelEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface EzvizChannelRepository extends JpaRepository<EzvizChannelEntity, Long> {
    List<EzvizChannelEntity> findByDeviceIdAndDeletedAtIsNull(Long deviceId);
    Optional<EzvizChannelEntity> findByDeviceIdAndChannelNoAndDeletedAtIsNull(Long deviceId, Integer channelNo);
}
