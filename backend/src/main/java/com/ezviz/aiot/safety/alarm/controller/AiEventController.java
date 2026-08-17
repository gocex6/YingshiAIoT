package com.ezviz.aiot.safety.alarm.controller;

import com.ezviz.aiot.safety.alarm.dto.AiEventResponse;
import com.ezviz.aiot.safety.alarm.service.AiEventQueryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/ai-events")
public class AiEventController {

    private final AiEventQueryService service;

    public AiEventController(AiEventQueryService service) {
        this.service = service;
    }

    @GetMapping
    public List<AiEventResponse> list(
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) String eventType,
            @RequestParam(required = false) Integer size
    ) {
        return service.list(projectId, eventType, size);
    }
}
