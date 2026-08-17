package com.ezviz.aiot.safety.alarm.repository;

import com.ezviz.aiot.safety.alarm.entity.EventClipEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EventClipRepository extends JpaRepository<EventClipEntity, Long> {
    List<EventClipEntity> findByAlarmIdOrderByStartedAtAsc(Long alarmId);
}
