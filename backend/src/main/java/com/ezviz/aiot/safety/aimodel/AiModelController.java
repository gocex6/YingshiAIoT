package com.ezviz.aiot.safety.aimodel;

import com.ezviz.aiot.safety.aimodel.dto.AiModelDetectRequest;
import com.ezviz.aiot.safety.aimodel.dto.AiModelDetectResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/ai-model")
@Tag(name = "本地 AI 模型检测", description = "使用本地 YOLO 模型（helmet.pt）进行安全帽 & 反光衣检测")
public class AiModelController {

    private final AiModelService service;

    public AiModelController(AiModelService service) {
        this.service = service;
    }

    @GetMapping("/health")
    @Operation(summary = "检查 AI 模型服务状态")
    public ResponseEntity<Map<String, Object>> health() {
        boolean healthy = service.isHealthy();
        return ResponseEntity.ok(Map.of(
                "status", healthy ? "ok" : "unavailable",
                "modelServiceReachable", healthy
        ));
    }

    @PostMapping("/detect")
    @Operation(summary = "本地模型检测（安全帽 & 反光衣）")
    public ResponseEntity<AiModelDetectResponse> detect(@Valid @RequestBody AiModelDetectRequest request) {
        return ResponseEntity.ok(service.detect(request));
    }
}
