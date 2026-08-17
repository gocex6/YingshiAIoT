package com.ezviz.aiot.safety.audit.repository;

import com.ezviz.aiot.safety.audit.entity.OperationLogEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OperationLogRepository extends JpaRepository<OperationLogEntity, Long> {
}
