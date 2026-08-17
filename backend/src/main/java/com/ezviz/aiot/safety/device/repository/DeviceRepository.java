package com.ezviz.aiot.safety.device.repository;

import com.ezviz.aiot.safety.device.entity.DeviceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface DeviceRepository extends JpaRepository<DeviceEntity, Long>, JpaSpecificationExecutor<DeviceEntity> {

    Optional<DeviceEntity> findByIdAndDeletedAtIsNull(Long id);

    Optional<DeviceEntity> findByDeviceSerialAndDeletedAtIsNull(String deviceSerial);

    long countByAreaIdAndDeletedAtIsNull(Long areaId);
}
