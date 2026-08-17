package com.ezviz.aiot.safety.video.service;

import com.ezviz.aiot.safety.common.BusinessException;
import com.ezviz.aiot.safety.config.EzvizProperties;
import com.ezviz.aiot.safety.device.client.EzvizApiException;
import com.ezviz.aiot.safety.device.client.EzvizDeviceClient;
import com.ezviz.aiot.safety.device.dto.EzvizCaptureResult;
import com.ezviz.aiot.safety.video.client.EzvizMediaClient;
import com.ezviz.aiot.safety.video.dto.PointCapabilityResponse;
import com.ezviz.aiot.safety.video.dto.EzvizVideoAddress;
import com.ezviz.aiot.safety.video.dto.PlaybackAddressRequest;
import com.ezviz.aiot.safety.video.dto.PlaybackRecordResponse;
import com.ezviz.aiot.safety.video.dto.PreviewAddressRequest;
import com.ezviz.aiot.safety.video.dto.VideoAddressResponse;
import com.ezviz.aiot.safety.video.dto.VideoPointResponse;
import com.ezviz.aiot.safety.video.entity.VideoPlaybackRecordEntity;
import com.ezviz.aiot.safety.video.repository.CameraPointRepository;
import com.ezviz.aiot.safety.video.repository.PlaybackRecordProjection;
import com.ezviz.aiot.safety.video.repository.VideoPlaybackRecordRepository;
import com.ezviz.aiot.safety.video.repository.VideoPointProjection;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class VideoService {

    private static final Logger log = LoggerFactory.getLogger(VideoService.class);
    private static final DateTimeFormatter EZVIZ_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final CameraPointRepository cameraPointRepository;
    private final VideoPlaybackRecordRepository playbackRecordRepository;
    private final EzvizMediaClient mediaClient;
    private final EzvizDeviceClient deviceClient;
    private final EzvizProperties ezvizProperties;
    private final VideoSessionService videoSessionService;
    private final ObjectMapper objectMapper;

    public VideoService(
            CameraPointRepository cameraPointRepository,
            VideoPlaybackRecordRepository playbackRecordRepository,
            EzvizMediaClient mediaClient,
            EzvizDeviceClient deviceClient,
            EzvizProperties ezvizProperties,
            VideoSessionService videoSessionService,
            ObjectMapper objectMapper
    ) {
        this.cameraPointRepository = cameraPointRepository;
        this.playbackRecordRepository = playbackRecordRepository;
        this.mediaClient = mediaClient;
        this.deviceClient = deviceClient;
        this.ezvizProperties = ezvizProperties;
        this.videoSessionService = videoSessionService;
        this.objectMapper = objectMapper;
    }

    @Transactional(readOnly = true)
    public List<VideoPointResponse> listPoints(Long projectId) {
        return cameraPointRepository.findVideoPoints(projectId)
                .stream()
                .map(this::toPointResponse)
                .toList();
    }

    @Transactional
    public VideoAddressResponse getPreviewAddress(PreviewAddressRequest request) {
        VideoPointProjection point = findPoint(request.pointId());
        assertDeviceOnline(point);
        PointCapabilityResponse capability = toCapabilityResponse(point);

        if (capability.requiresAccessCode()) {
            ensureEncryptionOff(point.getDeviceSerial());
        }

        try {
            EzvizVideoAddress address = mediaClient.getLiveAddress(
                    point.getDeviceSerial(),
                    point.getChannelNo(),
                    resolveQuality(request.quality()),
                    capability.requiresAccessCode() ? videoSessionService.getValidCodeOrNull(request.pointId()) : null
            );
            return new VideoAddressResponse(
                    address.url(),
                    1,
                    address.expireTime(),
                    point.getDeviceSerial(),
                    point.getChannelNo(),
                    null,
                    null
            );
        } catch (EzvizApiException exception) {
            log.error("Failed to get live address, pointId={}, deviceSerial={}", request.pointId(), point.getDeviceSerial(), exception);
            throw toGatewayException(exception);
        }
    }

    private void ensureEncryptionOff(String deviceSerial) {
        try {
            deviceClient.disableVideoEncryption(deviceSerial);
            log.info("Auto-disabled encryption for device {}", deviceSerial);
        } catch (Exception e) {
            log.debug("Could not disable encryption for {} (may already be off): {}", deviceSerial, e.getMessage());
        }
    }

    @Transactional
    public VideoAddressResponse getPlaybackAddress(PlaybackAddressRequest request) {
        if (!request.startTime().isBefore(request.endTime())) {
            throw new BusinessException("INVALID_TIME_RANGE", "Start time must be earlier than end time", HttpStatus.BAD_REQUEST);
        }

        VideoPointProjection point = findPoint(request.pointId());
        assertDeviceOnline(point);
        PointCapabilityResponse capability = toCapabilityResponse(point);

        if (capability.requiresAccessCode()) {
            ensureEncryptionOff(point.getDeviceSerial());
        }

        try {
            EzvizVideoAddress address;
            try {
                address = mediaClient.getCloudVodAddress(
                        point.getDeviceSerial(),
                        point.getChannelNo(),
                        request.startTime().format(EZVIZ_TIME_FORMATTER),
                        request.endTime().format(EZVIZ_TIME_FORMATTER)
                );
            } catch (Exception vodEx) {
                log.warn("Cloud VOD failed, fallback to v2: {}", vodEx.getMessage());
                address = mediaClient.getPlaybackAddress(
                        point.getDeviceSerial(),
                        point.getChannelNo(),
                        request.startTime().format(EZVIZ_TIME_FORMATTER),
                        request.endTime().format(EZVIZ_TIME_FORMATTER),
                        resolveQuality(request.quality()),
                        capability.requiresAccessCode() ? videoSessionService.getValidCodeOrNull(request.pointId()) : null
                );
            }

            VideoPlaybackRecordEntity record = new VideoPlaybackRecordEntity();
            record.setProjectId(point.getProjectId());
            record.setDeviceId(point.getDeviceId());
            record.setPointId(point.getPointId());
            record.setRecordType("MANUAL_QUERY");
            record.setStartedAt(request.startTime());
            record.setEndedAt(request.endTime());
            record.setPlaybackUrl(address.url());
            playbackRecordRepository.save(record);

            return new VideoAddressResponse(
                    address.url(),
                    1,
                    address.expireTime(),
                    point.getDeviceSerial(),
                    point.getChannelNo(),
                    request.startTime(),
                    request.endTime()
            );
        } catch (EzvizApiException exception) {
            log.error("Failed to get playback address, pointId={}, deviceSerial={}", request.pointId(), point.getDeviceSerial(), exception);
            throw toGatewayException(exception);
        }
    }

    private String rtmpToHlsUrl(String rtmpUrl, String deviceSerial, int channelNo) {
        if (rtmpUrl == null || !rtmpUrl.contains("?")) return rtmpUrl;
        String query = rtmpUrl.substring(rtmpUrl.indexOf('?') + 1);
        if (!query.contains("supportH265")) query += "&supportH265=1";
        return "https://open.ys7.com/v3/openlive/" + deviceSerial + "_" + channelNo + "_1.m3u8?" + query;
    }

    @Transactional(readOnly = true)
    public List<PlaybackRecordResponse> listPlaybackRecords(Long projectId, Long pointId) {
        return playbackRecordRepository.findRecentRecords(projectId, pointId)
                .stream()
                .map(this::toPlaybackRecordResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PointCapabilityResponse getPointCapabilities(Long pointId) {
        return toCapabilityResponse(findPoint(pointId));
    }

    @Transactional(readOnly = true)
    public VideoPointProjection findPointProjection(Long pointId) {
        return findPoint(pointId);
    }

    VideoPointProjection findPoint(Long pointId) {
        return cameraPointRepository.findVideoPoint(pointId)
                .orElseThrow(() -> new BusinessException("VIDEO_POINT_NOT_FOUND", "Video point not found", HttpStatus.NOT_FOUND));
    }

    private void assertDeviceOnline(VideoPointProjection point) {
        if (!"ONLINE".equals(point.getOnlineStatus())) {
            throw new BusinessException("DEVICE_OFFLINE", "Device is offline; video address cannot be fetched", HttpStatus.CONFLICT);
        }
    }

    private BusinessException toGatewayException(EzvizApiException exception) {
        if (exception.getMessage() != null && exception.getMessage().contains("EZVIZ_ACCESS_TOKEN")) {
            return new BusinessException("EZVIZ_CONFIG_MISSING", "EZVIZ_ACCESS_TOKEN is not configured", HttpStatus.INTERNAL_SERVER_ERROR);
        }
        if (exception.isAccessCodeRequired()) {
            return new BusinessException("ACCESS_CODE_REQUIRED", "Device access code is required or expired", HttpStatus.CONFLICT);
        }
        return new BusinessException("EZVIZ_VIDEO_ADDRESS_FAILED", exception.getMessage(), HttpStatus.BAD_GATEWAY);
    }

    private int resolveQuality(Integer quality) {
        if (quality == null || quality < 1) {
            return 1;
        }
        return quality;
    }

    private VideoPointResponse toPointResponse(VideoPointProjection projection) {
        return new VideoPointResponse(
                projection.getPointId(),
                projection.getPointName(),
                projection.getDeviceId(),
                projection.getDeviceSerial(),
                projection.getDeviceName(),
                projection.getChannelNo(),
                projection.getAreaName(),
                projection.getOnlineStatus(),
                projection.getRiskType()
        );
    }

    private PointCapabilityResponse toCapabilityResponse(VideoPointProjection projection) {
        JsonNode capacity = fetchDeviceCapacity(projection.getDeviceSerial());
        boolean supportsPtz = parsePtzSupport(projection, capacity);
        boolean supportsCapture = parseCaptureSupport(capacity);
        boolean requiresAccessCode = parseAccessCodeRequired(capacity, projection.getCapabilityJson());
        return new PointCapabilityResponse(
                projection.getPointId(),
                projection.getPointName(),
                projection.getDeviceSerial(),
                projection.getChannelNo(),
                projection.getOnlineStatus(),
                projection.getChannelStatus(),
                projection.getDeviceType(),
                supportsCapture,
                supportsPtz,
                requiresAccessCode,
                requiresAccessCode ? videoSessionService.getStatus(projection.getPointId()) : "NOT_REQUIRED"
        );
    }

    private JsonNode fetchDeviceCapacity(String deviceSerial) {
        try {
            return deviceClient.getDeviceCapacity(deviceSerial);
        } catch (Exception e) {
            log.debug("Failed to fetch device capacity for {}, falling back to cached/heuristic", deviceSerial);
            return null;
        }
    }

    private boolean parsePtzSupport(VideoPointProjection projection, JsonNode capacity) {
        if (capacity != null) {
            int leftRight = capacity.path("ptz_left_right").asInt(0);
            int topBottom = capacity.path("ptz_top_bottom").asInt(0);
            if (leftRight == 1 || topBottom == 1) return true;
        }
        return projection.getDeviceType() != null && projection.getDeviceType().toUpperCase().contains("PTZ");
    }

    private boolean parseCaptureSupport(JsonNode capacity) {
        if (capacity != null) {
            return capacity.path("support_capture").asInt(0) == 1;
        }
        return false;
    }

    private boolean parseAccessCodeRequired(JsonNode capacity, String cachedCapabilityJson) {
        if (capacity != null) {
            return capacity.path("support_encrypt").asInt(0) == 1;
        }
        if (cachedCapabilityJson == null || cachedCapabilityJson.isBlank()) {
            return false;
        }
        try {
            String serialized = objectMapper.readTree(cachedCapabilityJson).toString().toLowerCase();
            return serialized.contains("encrypt") || serialized.contains("verifycode") || serialized.contains("accesscode");
        } catch (Exception ignored) {
            String normalized = cachedCapabilityJson.toLowerCase();
            return normalized.contains("encrypt") || normalized.contains("verifycode") || normalized.contains("accesscode");
        }
    }

    private PlaybackRecordResponse toPlaybackRecordResponse(PlaybackRecordProjection projection) {
        return new PlaybackRecordResponse(
                projection.getId(),
                projection.getPointId(),
                projection.getPointName(),
                projection.getDeviceName(),
                projection.getDeviceSerial(),
                projection.getRecordType(),
                projection.getStartedAt(),
                projection.getEndedAt(),
                projection.getPlaybackUrl()
        );
    }

    public EzvizCaptureResult captureImage(String deviceSerial, int channelNo, int quality) {
        return deviceClient.captureImage(deviceSerial, channelNo, quality);
    }

    public void enableEncryption(String deviceSerial) {
        deviceClient.enableVideoEncryption(deviceSerial);
    }

    public void disableEncryption(String deviceSerial) {
        deviceClient.disableVideoEncryption(deviceSerial);
    }

    public void setEncryptionPassword(String deviceSerial, String password) {
        if (password == null || password.isBlank()) {
            throw new BusinessException("VALIDATION_ERROR", "Password is required", HttpStatus.BAD_REQUEST);
        }
        deviceClient.updateVideoEncryptionPassword(deviceSerial, password);
    }
}
