package com.ezviz.aiot.safety.device.service;

import com.ezviz.aiot.safety.common.BusinessException;
import com.ezviz.aiot.safety.device.client.EzvizDeviceClient;
import com.ezviz.aiot.safety.device.dto.AuthorizationResponse;
import com.ezviz.aiot.safety.device.dto.ChannelRenameResponse;
import com.ezviz.aiot.safety.device.dto.DeviceResponse;
import com.ezviz.aiot.safety.device.dto.DeviceSupportDto;
import com.ezviz.aiot.safety.device.dto.DeviceVersionDto;
import com.ezviz.aiot.safety.device.dto.UpdateDeviceRequest;
import com.ezviz.aiot.safety.device.entity.DeviceEntity;
import com.ezviz.aiot.safety.device.repository.DeviceRepository;
import com.ezviz.aiot.safety.video.entity.CameraPointEntity;
import com.ezviz.aiot.safety.video.repository.CameraPointRepository;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class DeviceService {

    private final DeviceRepository deviceRepository;
    private final DeviceCapabilityService capabilityService;
    private final EzvizDeviceClient deviceClient;
    private final CameraPointRepository cameraPointRepository;

    public DeviceService(DeviceRepository deviceRepository, DeviceCapabilityService capabilityService, EzvizDeviceClient deviceClient, CameraPointRepository cameraPointRepository) {
        this.deviceRepository = deviceRepository;
        this.capabilityService = capabilityService;
        this.deviceClient = deviceClient;
        this.cameraPointRepository = cameraPointRepository;
    }

    @Transactional(readOnly = true)
    public List<DeviceResponse> listDevices(String keyword, String onlineStatus, Long projectId) {
        return deviceRepository.findAll(buildSpecification(keyword, onlineStatus, projectId))
                .stream()
                .map(DeviceMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public DeviceResponse getDevice(Long id) {
        return DeviceMapper.toResponse(findActiveDevice(id));
    }

    @Transactional
    public DeviceResponse updateDevice(Long id, UpdateDeviceRequest request) {
        if (request.deviceName() == null || request.deviceName().isBlank()) {
            throw new BusinessException("VALIDATION_ERROR", "设备名称不能为空", HttpStatus.BAD_REQUEST);
        }
        DeviceEntity device = findActiveDevice(id);
        device.setDeviceName(request.deviceName().trim());
        device.setLocation(normalizeBlank(request.location()));
        device.setRemark(normalizeBlank(request.remark()));
        return DeviceMapper.toResponse(deviceRepository.save(device));
    }

    private DeviceEntity findActiveDevice(Long id) {
        return deviceRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new BusinessException("DEVICE_NOT_FOUND", "设备不存在", HttpStatus.NOT_FOUND));
    }

    private Specification<DeviceEntity> buildSpecification(String keyword, String onlineStatus, Long projectId) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(criteriaBuilder.isNull(root.get("deletedAt")));

            if (projectId != null) {
                predicates.add(criteriaBuilder.equal(root.get("projectId"), projectId));
            }
            if (onlineStatus != null && !onlineStatus.isBlank()) {
                predicates.add(criteriaBuilder.equal(root.get("onlineStatus"), onlineStatus.trim().toUpperCase()));
            }
            if (keyword != null && !keyword.isBlank()) {
                String pattern = "%" + keyword.trim().toLowerCase() + "%";
                predicates.add(criteriaBuilder.or(
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("deviceName")), pattern),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("deviceSerial")), pattern),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("location")), pattern)
                ));
            }

            return criteriaBuilder.and(predicates.toArray(Predicate[]::new));
        };
    }

    private String normalizeBlank(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    public DeviceSupportDto getDeviceSupport(Long deviceId) {
        DeviceEntity device = findActiveDevice(deviceId);
        var result = deviceClient.checkEzvizSupport(device.getModel(), "");
        return new DeviceSupportDto(result.model(), result.version(), result.supported());
    }

    public JsonNode getDeviceCapabilities(Long deviceId) {
        return capabilityService.getCapabilities(deviceId);
    }

    public JsonNode getDeviceStatus(Long deviceId) {
        return capabilityService.getStatus(deviceId);
    }

    public DeviceVersionDto getDeviceVersion(Long deviceId) {
        DeviceEntity device = findActiveDevice(deviceId);
        var versionNode = deviceClient.getDeviceVersion(device.getDeviceSerial());
        return new DeviceVersionDto(device.getDeviceSerial(),
                versionNode.path("currentVersion").asText(""),
                versionNode.path("latestVersion").asText(""));
    }

    @Transactional
    public ChannelRenameResponse renameChannel(Long deviceId, Integer channelNo, String newName) {
        if (newName == null || newName.isBlank()) {
            throw new BusinessException("VALIDATION_ERROR", "Channel name is required", HttpStatus.BAD_REQUEST);
        }
        DeviceEntity device = findActiveDevice(deviceId);
        deviceClient.renameChannel(device.getDeviceSerial(), channelNo, newName.trim());
        var point = cameraPointRepository
                .findFirstByDeviceIdAndChannelNoAndDeletedAtIsNullOrderByIdAsc(deviceId, channelNo)
                .orElse(null);
        if (point != null) {
            point.setChannelName(newName.trim());
            point.setPointName(newName.trim());
            cameraPointRepository.save(point);
        }
        capabilityService.invalidateCache(deviceId);
        return new ChannelRenameResponse(device.getDeviceSerial(), channelNo, newName.trim());
    }

    public AuthorizationResponse authorizeDevice(Long deviceId, String mode) {
        DeviceEntity device = findActiveDevice(deviceId);
        return new AuthorizationResponse(device.getDeviceSerial(), mode, "NOT_IMPLEMENTED");
    }
}
