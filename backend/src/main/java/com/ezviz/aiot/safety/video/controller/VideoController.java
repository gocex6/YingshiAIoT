package com.ezviz.aiot.safety.video.controller;

import com.ezviz.aiot.safety.device.dto.EzvizCaptureResult;
import com.ezviz.aiot.safety.video.dto.AccessCodeSessionRequest;
import com.ezviz.aiot.safety.video.dto.AccessCodeSessionResponse;
import com.ezviz.aiot.safety.video.dto.CaptureRequest;
import com.ezviz.aiot.safety.video.dto.PlaybackAddressRequest;
import com.ezviz.aiot.safety.video.dto.PlaybackRecordResponse;
import com.ezviz.aiot.safety.video.dto.PointCapabilityResponse;
import com.ezviz.aiot.safety.video.dto.PtzActionResponse;
import com.ezviz.aiot.safety.video.dto.PtzCommandRequest;
import com.ezviz.aiot.safety.video.dto.PtzPresetCreateResponse;
import com.ezviz.aiot.safety.video.dto.PtzPresetResponse;
import com.ezviz.aiot.safety.video.dto.PreviewAddressRequest;
import com.ezviz.aiot.safety.video.dto.VideoAddressResponse;
import com.ezviz.aiot.safety.video.dto.VideoPointResponse;
import com.ezviz.aiot.safety.video.service.HlsProxyService;
import com.ezviz.aiot.safety.video.service.PtzService;
import com.ezviz.aiot.safety.video.service.VideoService;
import com.ezviz.aiot.safety.video.service.VideoSessionService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.util.List;

@RestController
@RequestMapping("/api/video")
public class VideoController {

    private final VideoService videoService;
    private final PtzService ptzService;
    private final VideoSessionService videoSessionService;
    private final HlsProxyService hlsProxyService;

    public VideoController(VideoService videoService, PtzService ptzService, VideoSessionService videoSessionService, HlsProxyService hlsProxyService) {
        this.videoService = videoService;
        this.ptzService = ptzService;
        this.videoSessionService = videoSessionService;
        this.hlsProxyService = hlsProxyService;
    }

    @GetMapping("/points")
    public List<VideoPointResponse> listPoints(@RequestParam(required = false) Long projectId) {
        return videoService.listPoints(projectId);
    }

    @GetMapping("/points/{pointId}/capabilities")
    public PointCapabilityResponse getPointCapabilities(@PathVariable Long pointId) {
        return videoService.getPointCapabilities(pointId);
    }

    @PostMapping("/preview/address")
    public VideoAddressResponse getPreviewAddress(@Valid @RequestBody PreviewAddressRequest request) {
        return videoService.getPreviewAddress(request);
    }

    @PostMapping("/playback/address")
    public VideoAddressResponse getPlaybackAddress(@Valid @RequestBody PlaybackAddressRequest request) {
        return videoService.getPlaybackAddress(request);
    }

    @GetMapping("/playback/records")
    public List<PlaybackRecordResponse> listPlaybackRecords(
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) Long pointId
    ) {
        return videoService.listPlaybackRecords(projectId, pointId);
    }

    @PostMapping("/access-codes")
    public AccessCodeSessionResponse saveAccessCode(@Valid @RequestBody AccessCodeSessionRequest request, @RequestParam(required = false) Long projectId) {
        return videoSessionService.save(projectId != null ? projectId : 1L, request);
    }

    @DeleteMapping("/access-codes/{pointId}")
    public void clearAccessCode(@PathVariable Long pointId, @RequestParam(required = false) Long projectId) {
        videoSessionService.clear(projectId != null ? projectId : 1L, pointId);
    }

    @PostMapping("/ptz/start")
    public PtzActionResponse startPtz(@Valid @RequestBody PtzCommandRequest request) {
        return ptzService.start(request);
    }

    @PostMapping("/ptz/stop")
    public PtzActionResponse stopPtz(@RequestBody java.util.Map<String, Object> body) {
        Long pointId = Long.valueOf(body.get("pointId").toString());
        return ptzService.stop(pointId);
    }

    @GetMapping("/ptz/presets")
    public List<PtzPresetResponse> listPtzPresets(@RequestParam Long pointId) {
        return ptzService.listPresets(pointId);
    }

    @PostMapping("/ptz/presets/{presetId}/goto")
    public PtzActionResponse gotoPreset(@PathVariable Integer presetId, @RequestParam Long pointId) {
        return ptzService.gotoPreset(pointId, presetId);
    }

    @PostMapping("/capture")
    public EzvizCaptureResult captureImage(@RequestBody CaptureRequest request) {
        return videoService.captureImage(request.deviceSerial(), request.channelNo(), request.quality());
    }

    @PostMapping("/ptz/presets")
    public PtzPresetCreateResponse createPreset(@RequestBody java.util.Map<String, Object> body) {
        Long pointId = Long.valueOf(body.get("pointId").toString());
        String presetName = (String) body.get("presetName");
        var result = ptzService.createPreset(pointId, presetName);
        return new PtzPresetCreateResponse(pointId, presetName, pointId);
    }

    @DeleteMapping("/ptz/presets/{presetId}")
    public void deletePreset(@PathVariable Long presetId) {
        ptzService.deletePreset(presetId);
    }

    @PostMapping("/encryption/enable")
    public void enableEncryption(@RequestParam String deviceSerial) {
        videoService.enableEncryption(deviceSerial);
    }

    @PostMapping("/encryption/disable")
    public void disableEncryption(@RequestParam String deviceSerial) {
        videoService.disableEncryption(deviceSerial);
    }

    @PostMapping("/encryption/password")
    public void setEncryptionPassword(@RequestParam String deviceSerial, @RequestParam String password) {
        videoService.setEncryptionPassword(deviceSerial, password);
    }

    @GetMapping(value = "/stream/{pointId}/live.m3u8", produces = "application/vnd.apple.mpegurl")
    public ResponseEntity<String> getProxiedPlaylist(@PathVariable Long pointId) {
        String playlist = hlsProxyService.getProxiedPlaylist(pointId);
        return ResponseEntity.ok()
                .contentType(MediaType.valueOf("application/vnd.apple.mpegurl"))
                .body(playlist);
    }

    @GetMapping(value = "/stream/{pointId}/playback.m3u8", produces = "application/vnd.apple.mpegurl")
    public ResponseEntity<String> getPlaybackProxiedPlaylist(
            @PathVariable Long pointId,
            @RequestParam String startTime,
            @RequestParam String endTime,
            @RequestParam(defaultValue = "1") int quality) {
        String playlist = hlsProxyService.getPlaybackProxiedPlaylist(pointId, startTime, endTime, quality);
        return ResponseEntity.ok()
                .contentType(MediaType.valueOf("application/vnd.apple.mpegurl"))
                .body(playlist);
    }

    @GetMapping("/stream/{pointId}/ts")
    public ResponseEntity<StreamingResponseBody> proxyTsSegment(
            @PathVariable Long pointId,
            @RequestParam String u) {
        return ResponseEntity.ok()
                .contentType(MediaType.valueOf("video/mp2t"))
                .body(hlsProxyService.proxyTsSegment(pointId, u));
    }
}
