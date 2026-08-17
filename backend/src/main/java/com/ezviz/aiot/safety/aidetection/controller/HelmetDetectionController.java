package com.ezviz.aiot.safety.aidetection.controller;

import com.ezviz.aiot.safety.aidetection.dto.AiDetectionRequest;
import com.ezviz.aiot.safety.aidetection.dto.AiDetectionResponse;
import com.ezviz.aiot.safety.aidetection.dto.DetectionRecordItem;
import com.ezviz.aiot.safety.aidetection.service.HelmetDetectionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/detect/helmet")
@Tag(name = "安全帽检测", description = "安全帽佩戴检测")
public class HelmetDetectionController {

    private final HelmetDetectionService service;

    public HelmetDetectionController(HelmetDetectionService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(summary = "安全帽检测")
    public ResponseEntity<AiDetectionResponse> detect(@Valid @RequestBody AiDetectionRequest request) {
        return ResponseEntity.ok(service.detect(request));
    }

    @PostMapping("/history")
    @Operation(summary = "安全帽检测历史")
    public ResponseEntity<Page<DetectionRecordItem>> history(@RequestBody Map<String, Object> body) {
        Long projectId = body.containsKey("projectId") ? Long.valueOf(body.get("projectId").toString()) : null;
        int page = body.containsKey("page") ? Integer.parseInt(body.get("page").toString()) : 0;
        int size = body.containsKey("size") ? Integer.parseInt(body.get("size").toString()) : 20;
        return ResponseEntity.ok(service.getHistory(projectId, page, size));
    }
}
