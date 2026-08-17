package com.ezviz.aiot.safety.alarm.repository;

import com.ezviz.aiot.safety.alarm.entity.AlarmRawEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface AlarmRawRepository extends JpaRepository<AlarmRawEntity, Long> {
    Optional<AlarmRawEntity> findByAlarmIdAndSourceType(Long alarmId, String sourceType);
    List<AlarmRawEntity> findByAlarmIdOrderByReceivedAtDesc(Long alarmId);
}
