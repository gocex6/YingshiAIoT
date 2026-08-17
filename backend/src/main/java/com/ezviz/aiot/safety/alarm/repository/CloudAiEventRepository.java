package com.ezviz.aiot.safety.alarm.repository;

import com.ezviz.aiot.safety.alarm.entity.CloudAiEventEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CloudAiEventRepository extends JpaRepository<CloudAiEventEntity, Long> {
    List<CloudAiEventEntity> findByProjectIdAndEventTypeOrderByEventTimeDesc(Long projectId, String eventType);
    List<CloudAiEventEntity> findByProjectIdOrderByEventTimeDesc(Long projectId);
}
