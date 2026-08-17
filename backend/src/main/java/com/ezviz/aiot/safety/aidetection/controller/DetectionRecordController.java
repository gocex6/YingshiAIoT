package com.ezviz.aiot.safety.aidetection.controller;

import com.ezviz.aiot.safety.aidetection.dto.DetectionRecordItem;
import com.ezviz.aiot.safety.aidetection.entity.AiDetectionRecordEntity;
import com.ezviz.aiot.safety.aidetection.repository.AiDetectionRecordRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/detect/records")
@Tag(name = "检测记录", description = "通用检测记录查询")
public class DetectionRecordController {

    private final AiDetectionRecordRepository recordRepo;

    public DetectionRecordController(AiDetectionRecordRepository recordRepo) {
        this.recordRepo = recordRepo;
    }

    @GetMapping
    @Operation(summary = "分页查询检测记录")
    public ResponseEntity<Page<DetectionRecordItem>> list(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Long projectId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<AiDetectionRecordEntity> records;
        if (type != null && projectId != null) {
            records = recordRepo.findByDetectionTypeAndProjectIdOrderByDetectedAtDesc(type, projectId, PageRequest.of(page, size));
        } else if (type != null) {
            records = recordRepo.findByDetectionTypeOrderByDetectedAtDesc(type, PageRequest.of(page, size));
        } else if (projectId != null) {
            records = recordRepo.findByProjectIdOrderByDetectedAtDesc(projectId, PageRequest.of(page, size));
        } else {
            records = recordRepo.findAllByOrderByDetectedAtDesc(PageRequest.of(page, size));
        }
        return ResponseEntity.ok(records.map(r -> new DetectionRecordItem(
                r.getId(), r.getDetectionType(), r.getProjectId(),
                r.getDeviceSerial(), r.getViolationCount(), r.getStatus(), r.getDetectedAt())));
    }

    @GetMapping("/{id}")
    @Operation(summary = "查询单条检测记录详情")
    public ResponseEntity<DetectionRecordItem> getById(@PathVariable Long id) {
        return recordRepo.findById(id)
                .map(r -> new DetectionRecordItem(
                        r.getId(), r.getDetectionType(), r.getProjectId(),
                        r.getDeviceSerial(), r.getViolationCount(), r.getStatus(), r.getDetectedAt()))
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
