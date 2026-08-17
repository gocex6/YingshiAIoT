package com.ezviz.aiot.safety.face.controller;

import com.ezviz.aiot.safety.face.dto.*;
import com.ezviz.aiot.safety.face.service.FaceRecognitionLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/face")
@Tag(name = "人脸识别日志", description = "人脸抓拍识别记录与审核")
public class FaceRecognitionLogController {

    private final FaceRecognitionLogService logService;

    public FaceRecognitionLogController(FaceRecognitionLogService logService) {
        this.logService = logService;
    }

    @PostMapping("/capture-recognize")
    @Operation(summary = "抓拍并识别人脸")
    public ResponseEntity<FaceRecognitionLogItem> captureAndRecognize(@RequestBody Map<String, Object> body) {
        Long projectId = body.get("projectId") != null ? Long.valueOf(body.get("projectId").toString()) : 1L;
        String deviceSerial = (String) body.get("deviceSerial");
        String image = (String) body.get("image");
        return ResponseEntity.ok(logService.captureAndRecognize(projectId, deviceSerial, image));
    }

    @GetMapping("/recognition-logs")
    @Operation(summary = "分页查询识别记录")
    public ResponseEntity<Page<FaceRecognitionLogItem>> list(
            @RequestParam(required = false) Long projectId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(logService.list(projectId != null ? projectId : 1L, page, size));
    }

    @PutMapping("/recognition-logs/{id}/judge")
    @Operation(summary = "管理员审核判定（CORRECT / INCORRECT）")
    public ResponseEntity<FaceRecognitionLogItem> judge(@PathVariable Long id, @RequestBody JudgmentRequest body) {
        return ResponseEntity.ok(logService.judge(id, body.judgment()));
    }

    @GetMapping("/recognition-accuracy")
    @Operation(summary = "人脸识别准确率统计")
    public ResponseEntity<AccuracySummary> accuracy(@RequestParam(required = false) Long projectId) {
        return ResponseEntity.ok(logService.accuracySummary(projectId != null ? projectId : 1L));
    }
}
