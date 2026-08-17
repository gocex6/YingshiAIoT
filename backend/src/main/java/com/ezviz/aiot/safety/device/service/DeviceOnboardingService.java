package com.ezviz.aiot.safety.device.service;

import com.ezviz.aiot.safety.audit.service.AuditTrailService;
import com.ezviz.aiot.safety.common.BusinessException;
import com.ezviz.aiot.safety.device.client.EzvizDeviceClient;
import com.ezviz.aiot.safety.device.dto.EzvizAddDeviceResult;
import com.ezviz.aiot.safety.device.dto.OnboardDeviceRequest;
import com.ezviz.aiot.safety.device.dto.OnboardDeviceResponse;
import com.ezviz.aiot.safety.device.entity.DeviceEntity;
import com.ezviz.aiot.safety.device.repository.DeviceRepository;
import com.ezviz.aiot.safety.ezviz.client.EzvizAuthClient;
import com.ezviz.aiot.safety.ezviz.dto.EzvizAuthResponse;
import com.ezviz.aiot.safety.security.CurrentUser;
import com.ezviz.aiot.safety.video.entity.CameraPointEntity;
import com.ezviz.aiot.safety.video.repository.CameraPointRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class DeviceOnboardingService {

    private static final Logger log = LoggerFactory.getLogger(DeviceOnboardingService.class);

    private final EzvizDeviceClient deviceClient;
    private final EzvizAuthClient ezvizAuthClient;
    private final DeviceRepository deviceRepository;
    private final CameraPointRepository cameraPointRepository;
    private final DeviceSyncService deviceSyncService;
    private final AuditTrailService auditTrailService;
    private final CurrentUser currentUser;

    public DeviceOnboardingService(EzvizDeviceClient deviceClient, EzvizAuthClient ezvizAuthClient,
                                   DeviceRepository deviceRepository, CameraPointRepository cameraPointRepository,
                                   DeviceSyncService deviceSyncService, AuditTrailService auditTrailService,
                                   CurrentUser currentUser) {
        this.deviceClient = deviceClient;
        this.ezvizAuthClient = ezvizAuthClient;
        this.deviceRepository = deviceRepository;
        this.cameraPointRepository = cameraPointRepository;
        this.deviceSyncService = deviceSyncService;
        this.auditTrailService = auditTrailService;
        this.currentUser = currentUser;
    }

    @Transactional
    public OnboardDeviceResponse onboard(OnboardDeviceRequest request, Long projectId) {
        Long resolvedProjectId = projectId != null ? projectId : currentUser.projectIdOrNull();
        if (resolvedProjectId == null) throw new BusinessException("MISSING_PROJECT_ID", "无法确定项目ID", HttpStatus.BAD_REQUEST);

        String serial = request.deviceSerial().toUpperCase().trim();
        String validateCode = request.validateCode().toUpperCase().trim();

        EzvizAddDeviceResult result = deviceClient.addDevice(serial, validateCode);

        if (result.success()) {
            return handleAddSuccess(serial, request, resolvedProjectId);
        }

        if (result.isAlreadyAdded()) {
            syncDeviceIfNeeded(serial, resolvedProjectId);
            auditTrailService.record(resolvedProjectId, currentUser.userIdOrNull(), "DEVICE", "ONBOARD_ALREADY_ADDED",
                    "Device already added: " + serial, null, "SUCCESS");
            return OnboardDeviceResponse.alreadyAdded(serial);
        }

        if (result.needsAuthorization()) {
            log.info("Device {} requires authorization, code={}, running auth flow", serial, result.code());
            auditTrailService.record(resolvedProjectId, currentUser.userIdOrNull(), "DEVICE", "ONBOARD_AUTH_START",
                    "Device authorization started: " + serial + " (code=" + result.code() + ")", null, "PROCESSING");

            boolean authSuccess = runAuthorizationFlow(serial);

            if (authSuccess) {
                EzvizAddDeviceResult retryResult = deviceClient.addDevice(serial, validateCode);
                if (retryResult.success()) {
                    return handleAddSuccess(serial, request, resolvedProjectId);
                }
                log.warn("Authorization succeeded but add retry failed for device {}, code={}", serial, retryResult.code());
                auditTrailService.record(resolvedProjectId, currentUser.userIdOrNull(), "DEVICE", "ONBOARD_AUTH_FAILED",
                        "Auth passed but add retry failed: " + serial + " (code=" + retryResult.code() + ")", retryResult.message(), "FAILED");
                return OnboardDeviceResponse.failed(serial, "确权成功但添加重试失败: " + retryResult.message());
            }

            log.warn("Device {} authorization failed", serial);
            auditTrailService.record(resolvedProjectId, currentUser.userIdOrNull(), "DEVICE", "ONBOARD_AUTH_FAILED",
                    "Device authorization failed: " + serial, null, "FAILED");
            return OnboardDeviceResponse.failed(serial, "设备确权失败，请确认设备在线且验证码正确");
        }

        log.warn("Failed to add device {}, code={}, message={}", serial, result.code(), result.message());
        auditTrailService.record(resolvedProjectId, currentUser.userIdOrNull(), "DEVICE", "ONBOARD_FAILED",
                "Device add failed: " + serial + " (code=" + result.code() + ")", result.message(), "FAILED");

        if (result.isInvalidCode()) {
            return OnboardDeviceResponse.failed(serial, "设备验证码错误，请检查设备机身标签上的6位大写验证码");
        }
        if (result.isDeviceNotExist()) {
            return OnboardDeviceResponse.failed(serial, "设备不存在或未注册至萤石云平台");
        }
        if (result.isDeviceOffline()) {
            return OnboardDeviceResponse.failed(serial, "设备不在线，请检查设备网络连接");
        }
        return OnboardDeviceResponse.failed(serial, result.message());
    }

    @Transactional
    public void removeDevice(Long deviceId, Long projectId) {
        Long resolvedProjectId = projectId != null ? projectId : currentUser.projectIdOrNull();
        if (resolvedProjectId == null) throw new BusinessException("MISSING_PROJECT_ID", "无法确定项目ID", HttpStatus.BAD_REQUEST);

        DeviceEntity device = deviceRepository.findByIdAndDeletedAtIsNull(deviceId)
                .orElseThrow(() -> new BusinessException("DEVICE_NOT_FOUND", "设备不存在", HttpStatus.NOT_FOUND));

        try {
            deviceClient.deleteDevice(device.getDeviceSerial());
        } catch (Exception e) {
            log.warn("Failed to delete device {} from EZVIZ cloud, proceeding with local deletion: {}",
                    device.getDeviceSerial(), e.getMessage());
        }

        device.setDeletedAt(LocalDateTime.now());
        deviceRepository.save(device);

        cameraPointRepository.findByDeviceIdAndDeletedAtIsNull(deviceId).forEach(point -> {
            point.setDeletedAt(LocalDateTime.now());
            cameraPointRepository.save(point);
        });

        auditTrailService.record(resolvedProjectId, currentUser.userIdOrNull(), "DEVICE", "DEVICE_REMOVE",
                "Device removed: " + device.getDeviceSerial(), null, "SUCCESS");
        log.info("Device {} removed from local DB and EZVIZ cloud", device.getDeviceSerial());
    }

    private boolean runAuthorizationFlow(String deviceSerial) {
        EzvizAuthResponse autoResult = ezvizAuthClient.autoAuthorize(deviceSerial);
        if (autoResult.success()) {
            log.info("Device {} auto-authorized successfully", deviceSerial);
            return true;
        }
        log.info("Device {} auto-authorize failed (code={}), trying offline confirm", deviceSerial, autoResult.code());

        EzvizAuthResponse offlineResult = ezvizAuthClient.offlineConfirm(deviceSerial);
        if (offlineResult.success()) {
            log.info("Device {} offline confirm passed", deviceSerial);
            EzvizAuthResponse onlineResult = ezvizAuthClient.onlineAuthorize(deviceSerial);
            if (onlineResult.success()) {
                log.info("Device {} online authorized successfully", deviceSerial);
                return true;
            }
            log.warn("Device {} online authorize failed: {}", deviceSerial, onlineResult.message());
            return false;
        }

        log.warn("Device {} offline confirm failed: {}", deviceSerial, offlineResult.message());
        return false;
    }

    private OnboardDeviceResponse handleAddSuccess(String serial, OnboardDeviceRequest request, Long projectId) {
        syncDeviceIfNeeded(serial, projectId);
        DeviceEntity device = updateDeviceMetadata(serial, request, projectId);
        auditTrailService.record(projectId, currentUser.userIdOrNull(), "DEVICE", "ONBOARD_SUCCESS",
                "Device onboarded: " + serial, null, "SUCCESS");
        return OnboardDeviceResponse.success(serial, device.getDeviceName());
    }

    private void syncDeviceIfNeeded(String serial, Long projectId) {
        try {
            deviceSyncService.syncDevices(projectId);
        } catch (Exception e) {
            log.warn("Device sync after onboarding partially failed for serial={}: {}", serial, e.getMessage());
        }
    }

    private DeviceEntity updateDeviceMetadata(String serial, OnboardDeviceRequest request, Long projectId) {
        DeviceEntity device = deviceRepository.findByDeviceSerialAndDeletedAtIsNull(serial)
                .orElse(null);
        if (device == null) return null;

        if (request.areaId() != null) {
            device.setAreaId(request.areaId());
        }
        if (request.location() != null && !request.location().isBlank()) {
            device.setRemark(request.location());
        }
        return deviceRepository.save(device);
    }
}
