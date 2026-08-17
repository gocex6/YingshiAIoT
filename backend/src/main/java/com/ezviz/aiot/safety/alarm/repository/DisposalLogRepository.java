package com.ezviz.aiot.safety.alarm.repository;

import com.ezviz.aiot.safety.alarm.entity.DisposalLogEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DisposalLogRepository extends JpaRepository<DisposalLogEntity, Long> {
}
