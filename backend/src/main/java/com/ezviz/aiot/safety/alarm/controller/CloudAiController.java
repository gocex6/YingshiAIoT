package com.ezviz.aiot.safety.alarm.controller;

import com.ezviz.aiot.safety.alarm.entity.CloudAiEventEntity;
import com.ezviz.aiot.safety.alarm.repository.CloudAiEventRepository;
import com.ezviz.aiot.safety.alarm.service.CloudAiIngestService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cloud-ai")
public class CloudAiController {

    private final CloudAiIngestService ingestService;
    private final CloudAiEventRepository repository;

    public CloudAiController(CloudAiIngestService ingestService, CloudAiEventRepository repository) {
        this.ingestService = ingestService;
        this.repository = repository;
    }

    @GetMapping("/events")
    public List<CloudAiEventEntity> listEvents(
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) String eventType
    ) {
        Long pid = projectId != null ? projectId : 1L;
        if (eventType != null && !eventType.isBlank()) {
            return repository.findByProjectIdAndEventTypeOrderByEventTimeDesc(pid, eventType);
        }
        return repository.findByProjectIdOrderByEventTimeDesc(pid);
    }

    @PostMapping("/events/helmet")
    public CloudAiEventEntity detectHelmet(@RequestBody Map<String, Object> body) {
        Long projectId = body.get("projectId") != null ? ((Number) body.get("projectId")).longValue() : 1L;
        String image = (String) body.get("image");
        int dataType = body.get("dataType") != null ? ((Number) body.get("dataType")).intValue() : 0;
        String deviceSerial = (String) body.get("deviceSerial");
        Integer channelNo = body.get("channelNo") != null ? ((Number) body.get("channelNo")).intValue() : null;
        return ingestService.detectHelmet(projectId, image, dataType, deviceSerial, channelNo);
    }

    @PostMapping("/events/person")
    public CloudAiEventEntity detectPerson(@RequestBody Map<String, Object> body) {
        Long projectId = body.get("projectId") != null ? ((Number) body.get("projectId")).longValue() : 1L;
        String image = (String) body.get("image");
        int dataType = body.get("dataType") != null ? ((Number) body.get("dataType")).intValue() : 0;
        String deviceSerial = (String) body.get("deviceSerial");
        Integer channelNo = body.get("channelNo") != null ? ((Number) body.get("channelNo")).intValue() : null;
        return ingestService.detectPerson(projectId, image, dataType, deviceSerial, channelNo);
    }
}
