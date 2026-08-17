package com.ezviz.aiot.safety.device.service;

import com.ezviz.aiot.safety.common.BusinessException;
import com.ezviz.aiot.safety.device.client.EzvizApiException;
import com.ezviz.aiot.safety.device.client.EzvizDeviceClient;
import com.ezviz.aiot.safety.device.dto.DeviceSyncResponse;
import com.ezviz.aiot.safety.device.dto.EzvizCameraItem;
import com.ezviz.aiot.safety.device.dto.EzvizDeviceItem;
import com.ezviz.aiot.safety.device.entity.DeviceEntity;
import com.ezviz.aiot.safety.device.repository.DeviceRepository;
import com.ezviz.aiot.safety.security.CurrentUser;
import com.ezviz.aiot.safety.video.entity.CameraPointEntity;
import com.ezviz.aiot.safety.video.repository.CameraPointRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DeviceSyncService {

    private static final Logger log = LoggerFactory.getLogger(DeviceSyncService.class);
    private static final int PAGE_SIZE = 50;

    private final DeviceRepository deviceRepository;
    private final CameraPointRepository cameraPointRepository;
    private final EzvizDeviceClient deviceClient;
    private final CurrentUser currentUser;

    public DeviceSyncService(DeviceRepository deviceRepository, CameraPointRepository cameraPointRepository, EzvizDeviceClient deviceClient, CurrentUser currentUser) {
        this.deviceRepository = deviceRepository;
        this.cameraPointRepository = cameraPointRepository;
        this.deviceClient = deviceClient;
        this.currentUser = currentUser;
    }

    @Transactional
    public DeviceSyncResponse syncDevices(Long projectId) {
        Long resolvedProjectId = projectId != null ? projectId : currentUser.projectIdOrNull();
        if (resolvedProjectId == null) throw new BusinessException("MISSING_PROJECT_ID", "无法确定项目ID", HttpStatus.BAD_REQUEST);
        int created = 0;
        int updated = 0;
        int failed = 0;
        int channelCreated = 0;
        int channelUpdated = 0;
        int channelFailed = 0;
        int pageStart = 0;

        log.info("Starting Ezviz device sync, projectId={}", resolvedProjectId);

        try {
            while (true) {
                List<EzvizDeviceItem> items = deviceClient.listDevices(pageStart, PAGE_SIZE);
                if (items.isEmpty()) {
                    break;
                }
                for (EzvizDeviceItem item : items) {
                    try {
                        DeviceUpsertResult result = upsertDevice(resolvedProjectId, item);
                        if (result.created()) {
                            created++;
                        } else {
                            updated++;
                        }
                        ChannelSyncResult channelResult = syncChannels(resolvedProjectId, result.device());
                        channelCreated += channelResult.created();
                        channelUpdated += channelResult.updated();
                        channelFailed += channelResult.failed();
                    } catch (RuntimeException exception) {
                        failed++;
                        log.error("Failed to upsert Ezviz device, serial={}", item.deviceSerial(), exception);
                    }
                }
                if (items.size() < PAGE_SIZE) {
                    break;
                }
                pageStart++;
            }
        } catch (EzvizApiException exception) {
            log.error("Ezviz device sync failed, projectId={}, created={}, updated={}, failed={}, channelFailed={}",
                    resolvedProjectId, created, updated, failed, channelFailed, exception);
            throw new BusinessException("EZVIZ_SYNC_FAILED", exception.getMessage(), HttpStatus.BAD_GATEWAY);
        }

        log.info("Finished Ezviz device sync, projectId={}, created={}, updated={}, failed={}, channelCreated={}, channelUpdated={}, channelFailed={}",
                resolvedProjectId, created, updated, failed, channelCreated, channelUpdated, channelFailed);
        return new DeviceSyncResponse(created, updated, failed, channelCreated, channelUpdated, channelFailed, "Sync completed");
    }

    private DeviceUpsertResult upsertDevice(Long projectId, EzvizDeviceItem item) {
        if (item.deviceSerial() == null || item.deviceSerial().isBlank()) {
            throw new IllegalArgumentException("deviceSerial is required");
        }

        DeviceEntity device = deviceRepository.findByDeviceSerialAndDeletedAtIsNull(item.deviceSerial())
                .orElseGet(DeviceEntity::new);
        boolean created = device.getId() == null;

        device.setProjectId(device.getProjectId() == null ? projectId : device.getProjectId());
        device.setDeviceSerial(item.deviceSerial());
        device.setDeviceName(defaultIfBlank(item.deviceName(), item.deviceSerial()));
        device.setDeviceType(defaultIfBlank(item.deviceType(), "CAMERA"));
        device.setModel(item.model());
        device.setChannelCount(item.channelCount() == null || item.channelCount() < 1 ? 1 : item.channelCount());
        device.setOnlineStatus(defaultIfBlank(item.onlineStatus(), "UNKNOWN"));
        device.setCapabilityJson(item.capabilityJson());

        LocalDateTime now = LocalDateTime.now();
        if ("ONLINE".equals(device.getOnlineStatus())) {
            device.setLastOnlineAt(now);
        } else if ("OFFLINE".equals(device.getOnlineStatus())) {
            device.setLastOfflineAt(now);
        }

        return new DeviceUpsertResult(deviceRepository.save(device), created);
    }

    private ChannelSyncResult syncChannels(Long projectId, DeviceEntity device) {
        int created = 0;
        int updated = 0;
        int failed = 0;
        int pageStart = 0;
        while (true) {
            List<EzvizCameraItem> cameras = deviceClient.listCameras(device.getDeviceSerial(), pageStart, PAGE_SIZE);
            if (cameras.isEmpty() && pageStart == 0 && (device.getChannelCount() == null || device.getChannelCount() <= 1)) {
                cameras = List.of(new EzvizCameraItem(device.getDeviceSerial(), 1, device.getDeviceName(), device.getOnlineStatus(), null));
            }
            if (cameras.isEmpty()) {
                break;
            }
            for (EzvizCameraItem camera : cameras) {
                try {
                    if (upsertCameraPoint(projectId, device, camera)) {
                        created++;
                    } else {
                        updated++;
                    }
                } catch (RuntimeException exception) {
                    failed++;
                    log.error("Failed to upsert camera point, deviceSerial={}, channelNo={}", device.getDeviceSerial(), camera.channelNo(), exception);
                }
            }
            if (cameras.size() < PAGE_SIZE) {
                break;
            }
            pageStart++;
        }
        return new ChannelSyncResult(created, updated, failed);
    }

    private boolean upsertCameraPoint(Long projectId, DeviceEntity device, EzvizCameraItem item) {
        int channelNo = item.channelNo() == null || item.channelNo() < 1 ? 1 : item.channelNo();
        CameraPointEntity point = cameraPointRepository
                .findFirstByDeviceIdAndChannelNoAndDeletedAtIsNullOrderByIdAsc(device.getId(), channelNo)
                .orElseGet(CameraPointEntity::new);
        boolean created = point.getId() == null;
        Long areaId = device.getAreaId();
        if (areaId == null) {
            areaId = cameraPointRepository.findDefaultAreaId(projectId)
                    .orElseThrow(() -> new IllegalStateException("No construction area found for project " + projectId));
        }
        point.setProjectId(projectId);
        point.setAreaId(areaId);
        point.setDeviceId(device.getId());
        point.setChannelNo(channelNo);
        point.setPointCode("EZVIZ-" + device.getDeviceSerial() + "-" + channelNo);
        point.setPointName(defaultIfBlank(item.channelName(), device.getDeviceName() + "-" + channelNo));
        point.setChannelName(defaultIfBlank(item.channelName(), point.getPointName()));
        point.setChannelStatus(defaultIfBlank(item.channelStatus(), "UNKNOWN"));
        point.setExternalChannelId(item.externalChannelId());
        point.setInstallLocation(defaultIfBlank(device.getLocation(), device.getDeviceName()));
        point.setRiskType("GENERAL");
        point.setStatus("ENABLED");
        point.setLastSyncAt(LocalDateTime.now());
        cameraPointRepository.save(point);
        return created;
    }

    private String defaultIfBlank(String value, String fallback) {
        if (value == null || value.isBlank()) {
            return fallback;
        }
        return value.trim();
    }

    private record DeviceUpsertResult(DeviceEntity device, boolean created) {
    }

    private record ChannelSyncResult(int created, int updated, int failed) {
    }
}
