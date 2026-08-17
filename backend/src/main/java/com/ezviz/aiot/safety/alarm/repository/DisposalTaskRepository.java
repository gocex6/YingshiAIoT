package com.ezviz.aiot.safety.alarm.repository;

import com.ezviz.aiot.safety.alarm.entity.DisposalTaskEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DisposalTaskRepository extends JpaRepository<DisposalTaskEntity, Long> {
    Optional<DisposalTaskEntity> findFirstByAlarmIdAndDeletedAtIsNullOrderByIdDesc(Long alarmId);
}
