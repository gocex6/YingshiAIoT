package com.ezviz.aiot.safety.alarm.repository;

import com.ezviz.aiot.safety.alarm.entity.HandleRecordEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HandleRecordRepository extends JpaRepository<HandleRecordEntity, Long> {
}
