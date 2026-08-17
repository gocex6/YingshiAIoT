package com.ezviz.aiot.safety.ezviz.repository;

import com.ezviz.aiot.safety.ezviz.entity.EzvizAlarmTypeMappingEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EzvizAlarmTypeMappingRepository extends JpaRepository<EzvizAlarmTypeMappingEntity, Long> {

    Optional<EzvizAlarmTypeMappingEntity> findByExternalTypeIgnoreCaseAndEnabledTrueAndDeletedAtIsNull(String externalType);

    List<EzvizAlarmTypeMappingEntity> findByDeletedAtIsNullOrderByExternalTypeAsc();
}
