package com.ezviz.aiot.safety.alarm.repository;

import com.ezviz.aiot.safety.alarm.entity.AlarmEventEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AlarmEventRepository extends JpaRepository<AlarmEventEntity, Long> {

    Optional<AlarmEventEntity> findBySourceAndSourceAlarmIdAndDeletedAtIsNull(String source, String sourceAlarmId);

    Optional<AlarmEventEntity> findBySourceAndPayloadHashAndDeletedAtIsNull(String source, String payloadHash);
}
