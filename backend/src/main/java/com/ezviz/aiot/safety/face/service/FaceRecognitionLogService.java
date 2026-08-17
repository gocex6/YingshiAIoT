package com.ezviz.aiot.safety.face.service;

import com.ezviz.aiot.safety.common.BusinessException;
import com.ezviz.aiot.safety.face.dto.*;
import com.ezviz.aiot.safety.face.entity.FaceRecognitionLogEntity;
import com.ezviz.aiot.safety.face.repository.FaceRecognitionLogRepository;
import com.ezviz.aiot.safety.security.CurrentUser;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Service
public class FaceRecognitionLogService {

    private static final Logger log = LoggerFactory.getLogger(FaceRecognitionLogService.class);

    private final FaceRecognitionLogRepository logRepo;
    private final FaceRecognitionService faceService;
    private final CurrentUser currentUser;
    private final ObjectMapper objectMapper;

    public FaceRecognitionLogService(FaceRecognitionLogRepository logRepo,
                                     FaceRecognitionService faceService,
                                     CurrentUser currentUser,
                                     ObjectMapper objectMapper) {
        this.logRepo = logRepo;
        this.faceService = faceService;
        this.currentUser = currentUser;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public FaceRecognitionLogItem captureAndRecognize(Long projectId, String deviceSerial, String image) {
        FaceSearchResponse searchResult;
        String errorNote = null;
        try {
            searchResult = faceService.identifyWorker(projectId, image);
        } catch (Exception e) {
            log.warn("Face search failed for device {}", deviceSerial, e);
            String msg = e.getMessage();
            if (msg != null && (msg.contains("人脸质量差") || msg.contains("face quality") || msg.contains("No face detected"))) {
                errorNote = "人脸质量不足：请确保人员正对摄像头、光线充足、面部清晰可见";
            } else {
                errorNote = "识别失败: " + (msg != null ? msg : "未知错误");
            }
            searchResult = FaceSearchResponse.empty();
        }

        FaceRecognitionLogEntity entity = new FaceRecognitionLogEntity();
        entity.setProjectId(projectId);
        entity.setDeviceSerial(deviceSerial);
        entity.setChannelNo(1);
        entity.setCaptureUrl(image);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setAdminJudgment("PENDING");

        if (searchResult.matched() && !searchResult.results().isEmpty()) {
            var best = searchResult.results().get(0);
            entity.setRecognizedName(best.name());
            entity.setFaceId(best.faceId());
            entity.setSimilarity(BigDecimal.valueOf(best.similarity()));
        } else {
            entity.setSimilarity(BigDecimal.ZERO);
        }
        entity.setErrorNote(errorNote);

        try {
            entity.setRawResponseJson(objectMapper.writeValueAsString(searchResult));
        } catch (Exception ignored) {}

        entity = logRepo.save(entity);
        return toItem(entity);
    }

    public Page<FaceRecognitionLogItem> list(Long projectId, int page, int size) {
        return logRepo.findByProjectIdOrderByCreatedAtDesc(projectId, PageRequest.of(page, size))
                .map(this::toItem);
    }

    @Transactional
    public FaceRecognitionLogItem judge(Long id, String judgment) {
        FaceRecognitionLogEntity entity = logRepo.findById(id)
                .orElseThrow(() -> new BusinessException("LOG_NOT_FOUND", "Recognition log not found", HttpStatus.NOT_FOUND));

        if (!"CORRECT".equals(judgment) && !"INCORRECT".equals(judgment)) {
            throw new BusinessException("INVALID_JUDGMENT", "Judgment must be CORRECT or INCORRECT", HttpStatus.BAD_REQUEST);
        }

        entity.setAdminJudgment(judgment);
        entity.setJudgedBy(currentUser.userIdOrNull());
        entity.setJudgedAt(LocalDateTime.now());
        entity = logRepo.save(entity);
        return toItem(entity);
    }

    public AccuracySummary accuracySummary(Long projectId) {
        long total = logRepo.countByProjectId(projectId);
        long correct = logRepo.countByProjectIdAndJudgment(projectId, "CORRECT");
        long incorrect = logRepo.countByProjectIdAndJudgment(projectId, "INCORRECT");
        long pending = logRepo.countByProjectIdAndJudgment(projectId, "PENDING");
        long reviewed = correct + incorrect;
        double accuracy = reviewed > 0 ? (double) correct / reviewed : 0;
        return new AccuracySummary(
                total, reviewed, correct, incorrect, pending,
                Math.round(accuracy * 10000.0) / 100.0,
                0
        );
    }

    private FaceRecognitionLogItem toItem(FaceRecognitionLogEntity e) {
        return new FaceRecognitionLogItem(
                e.getId(), e.getProjectId(), e.getDeviceSerial(), e.getChannelNo(),
                e.getCaptureUrl(), e.getRecognizedName(), e.getFaceId(),
                e.getSimilarity(), e.getAdminJudgment(), e.getErrorNote(),
                e.getJudgedBy(), e.getJudgedAt(), e.getCreatedAt(),
                e.getRawResponseJson()
        );
    }
}
