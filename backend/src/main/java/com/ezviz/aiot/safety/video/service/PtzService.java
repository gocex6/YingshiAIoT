package com.ezviz.aiot.safety.video.service;

import com.ezviz.aiot.safety.audit.service.AuditTrailService;
import com.ezviz.aiot.safety.common.BusinessException;
import com.ezviz.aiot.safety.device.client.EzvizApiException;
import com.ezviz.aiot.safety.video.client.EzvizMediaClient;
import com.ezviz.aiot.safety.security.CurrentUser;
import com.ezviz.aiot.safety.video.dto.PtzActionResponse;
import com.ezviz.aiot.safety.video.dto.PtzCommandRequest;
import com.ezviz.aiot.safety.video.dto.PtzPresetResponse;
import com.ezviz.aiot.safety.video.entity.PtzPresetEntity;
import com.ezviz.aiot.safety.video.repository.PtzPresetRepository;
import com.ezviz.aiot.safety.video.repository.VideoPointProjection;
import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PtzService {

    private static final Logger log = LoggerFactory.getLogger(PtzService.class);
    private static final List<PtzPresetResponse> DEFAULT_PRESETS = List.of(
            new PtzPresetResponse(1, "预置位 1"),
            new PtzPresetResponse(2, "预置位 2"),
            new PtzPresetResponse(3, "预置位 3"),
            new PtzPresetResponse(4, "预置位 4")
    );

    private final VideoService videoService;
    private final EzvizMediaClient mediaClient;
    private final AuditTrailService auditTrailService;
    private final CurrentUser currentUser;
    private final PtzPresetRepository presetRepository;

    public PtzService(VideoService videoService, EzvizMediaClient mediaClient, AuditTrailService auditTrailService, CurrentUser currentUser, PtzPresetRepository presetRepository) {
        this.videoService = videoService;
        this.mediaClient = mediaClient;
        this.auditTrailService = auditTrailService;
        this.currentUser = currentUser;
        this.presetRepository = presetRepository;
    }

    @Transactional(readOnly = true)
    public List<PtzPresetResponse> listPresets(Long pointId) {
        VideoPointProjection point = videoService.findPointProjection(pointId);
        ensureControllable(point, videoService.getPointCapabilities(pointId));
        return DEFAULT_PRESETS;
    }

    @Transactional
    public PtzActionResponse start(PtzCommandRequest request) {
        VideoPointProjection point = videoService.findPointProjection(request.pointId());
        ensureControllable(point, videoService.getPointCapabilities(request.pointId()));
        try {
            mediaClient.startPtz(point.getDeviceSerial(), point.getChannelNo(), request.command(), request.speed() == null ? 2 : request.speed());
            auditTrailService.record(point.getProjectId(), currentUser.userIdOrNull(), "VIDEO_PTZ", "START",
                    "PTZ start " + request.command() + " on point " + request.pointId(),
                    "{\"pointId\":" + request.pointId() + ",\"command\":\"" + request.command() + "\"}",
                    "SUCCESS");
            return new PtzActionResponse(request.pointId(), request.command(), "PTZ command started");
        } catch (EzvizApiException exception) {
            log.error("Failed to start PTZ, pointId={}, command={}", request.pointId(), request.command(), exception);
            throw new BusinessException("EZVIZ_PTZ_FAILED", exception.getMessage(), HttpStatus.BAD_GATEWAY);
        }
    }

    @Transactional
    public PtzActionResponse stop(Long pointId) {
        VideoPointProjection point = videoService.findPointProjection(pointId);
        ensureControllable(point, videoService.getPointCapabilities(pointId));
        try {
            mediaClient.stopPtz(point.getDeviceSerial(), point.getChannelNo());
            auditTrailService.record(point.getProjectId(), currentUser.userIdOrNull(), "VIDEO_PTZ", "STOP",
                    "PTZ stop on point " + pointId,
                    "{\"pointId\":" + pointId + "}",
                    "SUCCESS");
            return new PtzActionResponse(pointId, "STOP", "PTZ command stopped");
        } catch (EzvizApiException exception) {
            log.error("Failed to stop PTZ, pointId={}", pointId, exception);
            throw new BusinessException("EZVIZ_PTZ_FAILED", exception.getMessage(), HttpStatus.BAD_GATEWAY);
        }
    }

    @Transactional
    public PtzActionResponse gotoPreset(Long pointId, Integer presetId) {
        VideoPointProjection point = videoService.findPointProjection(pointId);
        ensureControllable(point, videoService.getPointCapabilities(pointId));
        try {
            mediaClient.gotoPreset(point.getDeviceSerial(), point.getChannelNo(), presetId);
            auditTrailService.record(point.getProjectId(), currentUser.userIdOrNull(), "VIDEO_PTZ", "PRESET_GOTO",
                    "PTZ goto preset " + presetId + " on point " + pointId,
                    "{\"pointId\":" + pointId + ",\"presetId\":" + presetId + "}",
                    "SUCCESS");
            return new PtzActionResponse(pointId, "PRESET_" + presetId, "PTZ preset triggered");
        } catch (EzvizApiException exception) {
            log.error("Failed to goto PTZ preset, pointId={}, presetId={}", pointId, presetId, exception);
            throw new BusinessException("EZVIZ_PTZ_FAILED", exception.getMessage(), HttpStatus.BAD_GATEWAY);
        }
    }

    @Transactional
    public PtzActionResponse createPreset(Long pointId, String presetName) {
        VideoPointProjection point = videoService.findPointProjection(pointId);
        ensureControllable(point, videoService.getPointCapabilities(pointId));
        try {
            JsonNode result = mediaClient.createPreset(point.getDeviceSerial(), point.getChannelNo(), presetName);
            int index = result.path("index").asInt(0);
            PtzPresetEntity entity = new PtzPresetEntity();
            entity.setPointId(pointId);
            entity.setPresetIndex(index > 0 ? index : (int) (presetRepository.count() + 1));
            entity.setPresetName(presetName);
            presetRepository.save(entity);
            auditTrailService.record(point.getProjectId(), currentUser.userIdOrNull(), "VIDEO_PTZ", "PRESET_CREATE",
                    "Created preset " + presetName + " on point " + pointId, "{}", "SUCCESS");
            return new PtzActionResponse(pointId, "PRESET_CREATE", "Preset created: " + presetName);
        } catch (EzvizApiException exception) {
            log.error("Failed to create PTZ preset, pointId={}", pointId, exception);
            throw new BusinessException("EZVIZ_PTZ_FAILED", exception.getMessage(), HttpStatus.BAD_GATEWAY);
        }
    }

    @Transactional
    public void deletePreset(Long presetId) {
        PtzPresetEntity entity = presetRepository.findById(presetId)
                .orElseThrow(() -> new BusinessException("PRESET_NOT_FOUND", "Preset not found", HttpStatus.NOT_FOUND));
        VideoPointProjection point = videoService.findPointProjection(entity.getPointId());
        try {
            mediaClient.deletePreset(point.getDeviceSerial(), point.getChannelNo(), entity.getPresetIndex());
            entity.setDeletedAt(java.time.LocalDateTime.now());
            presetRepository.save(entity);
        } catch (EzvizApiException exception) {
            log.error("Failed to delete PTZ preset, presetId={}", presetId, exception);
            throw new BusinessException("EZVIZ_PTZ_FAILED", exception.getMessage(), HttpStatus.BAD_GATEWAY);
        }
    }

    private void ensureControllable(VideoPointProjection point, com.ezviz.aiot.safety.video.dto.PointCapabilityResponse capability) {
        if (!"ONLINE".equals(point.getOnlineStatus())) {
            throw new BusinessException("DEVICE_OFFLINE", "PTZ control requires an online device", HttpStatus.CONFLICT);
        }
        if ("UNASSOCIATED".equalsIgnoreCase(point.getChannelStatus())) {
            throw new BusinessException("CHANNEL_UNASSOCIATED", "PTZ control is unavailable for unassociated channels", HttpStatus.CONFLICT);
        }
        if (!capability.supportsPtz()) {
            throw new BusinessException("PTZ_UNSUPPORTED", "This point does not support PTZ control", HttpStatus.CONFLICT);
        }
    }
}
