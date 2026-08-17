package com.ezviz.aiot.safety.face.controller;

import com.ezviz.aiot.safety.common.ApiErrorResponse;
import com.ezviz.aiot.safety.face.dto.*;
import com.ezviz.aiot.safety.face.service.FaceRecognitionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/face")
@Tag(name = "人脸识别", description = "人脸注册、搜索、身份核验")
public class FaceController {

    private final FaceRecognitionService faceService;

    public FaceController(FaceRecognitionService faceService) {
        this.faceService = faceService;
    }

    @GetMapping("/records")
    @Operation(summary = "列出所有人脸记录")
    public ResponseEntity<java.util.List<FaceRecordResponse>> listFaceRecords(@RequestParam(defaultValue = "1") Long projectId) {
        return ResponseEntity.ok(faceService.listFaceRecords(projectId));
    }

    @PostMapping("/collection/ensure")
    @Operation(summary = "确保项目人脸集合存在")
    public ResponseEntity<FaceCollectionResponse> ensureCollection(@RequestBody Map<String, Long> body) {
        Long projectId = body.getOrDefault("projectId", 1L);
        return ResponseEntity.ok(faceService.ensureCollection(projectId));
    }

    @PostMapping("/register")
    @Operation(summary = "注册工人人脸")
    public ResponseEntity<FaceRegistrationResponse> registerFace(@RequestBody Map<String, Object> body) {
        Object pid = body.get("personnelId");
        if (pid == null) {
            throw new IllegalArgumentException("personnelId is required");
        }
        Long personnelId = Long.valueOf(pid.toString());
        String image = (String) body.get("image");
        if (image == null || image.isBlank()) {
            throw new IllegalArgumentException("image is required");
        }
        return ResponseEntity.ok(faceService.registerWorkerFace(personnelId, image));
    }

    @DeleteMapping("/{personnelId}")
    @Operation(summary = "删除工人人脸")
    public ResponseEntity<Void> deleteFace(@PathVariable Long personnelId) {
        faceService.removeWorkerFace(personnelId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/search")
    @Operation(summary = "人脸搜索识别工人身份")
    public ResponseEntity<FaceSearchResponse> searchFace(@RequestBody Map<String, Object> body) {
        Long projectId = body.containsKey("projectId") ? Long.valueOf(body.get("projectId").toString()) : 1L;
        String image = (String) body.get("image");
        return ResponseEntity.ok(faceService.identifyWorker(projectId, image));
    }

    @PostMapping("/compare")
    @Operation(summary = "1:1 人脸对比")
    public ResponseEntity<FaceCompareResponse> compareFaces(@Valid @RequestBody FaceCompareRequest request) {
        return ResponseEntity.ok(faceService.compareFaces(request.image1(), request.image2()));
    }

    @PostMapping("/detect")
    @Operation(summary = "人脸检测")
    public ResponseEntity<FaceDetectResult> detectFace(@RequestBody Map<String, String> body) {
        return ResponseEntity.ok(faceService.detectFace(body.get("image")));
    }

    @PostMapping("/identity/check")
    @Operation(summary = "身份证二要素认证")
    public ResponseEntity<IdentityCheckResponse> checkIdentity(@Valid @RequestBody IdentityCheckRequest request) {
        return ResponseEntity.ok(faceService.verifyIdentity(request.name(), request.certificateNo()));
    }

    @PostMapping("/identity/picture-check")
    @Operation(summary = "身份证+人像核验")
    public ResponseEntity<IdentityPictureCheckResponse> checkIdentityWithPicture(
            @Valid @RequestBody IdentityPictureCheckRequest request) {
        return ResponseEntity.ok(faceService.verifyIdentityWithFace(
                request.name(), request.certificateNo(), request.image()));
    }
}
