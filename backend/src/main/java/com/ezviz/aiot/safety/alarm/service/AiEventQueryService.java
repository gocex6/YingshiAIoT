package com.ezviz.aiot.safety.alarm.service;

import com.ezviz.aiot.safety.alarm.dto.AiEventResponse;
import com.ezviz.aiot.safety.alarm.repository.AiEventListProjection;
import com.ezviz.aiot.safety.alarm.repository.AiEventRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AiEventQueryService {

    private final AiEventRepository repository;

    public AiEventQueryService(AiEventRepository repository) {
        this.repository = repository;
    }

    public List<AiEventResponse> list(Long projectId, String eventType, Integer size) {
        int resolvedSize = size == null || size < 1 || size > 200 ? 50 : size;
        String resolvedType = eventType == null || eventType.isBlank() ? null : eventType;
        return repository.findRecentEvents(projectId, resolvedType, resolvedSize).stream().map(this::toResponse).toList();
    }

    private AiEventResponse toResponse(AiEventListProjection event) {
        return new AiEventResponse(
                event.getId(),
                event.getEventNo(),
                event.getEventType(),
                event.getConfidence(),
                event.getEventTime(),
                event.getNormalizedStatus(),
                event.getDeviceName(),
                event.getDeviceSerial(),
                event.getPointName(),
                event.getAreaName()
        );
    }
}
