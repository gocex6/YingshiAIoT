package com.ezviz.aiot.safety.device.controller;

import com.ezviz.aiot.safety.device.dto.AuthorizationResponse;
import com.ezviz.aiot.safety.device.dto.ChannelRenameResponse;
import com.ezviz.aiot.safety.device.dto.DeviceResponse;
import com.ezviz.aiot.safety.device.dto.DeviceSupportDto;
import com.ezviz.aiot.safety.device.dto.DeviceSyncResponse;
import com.ezviz.aiot.safety.device.dto.DeviceVersionDto;
import com.ezviz.aiot.safety.device.dto.OnboardDeviceRequest;
import com.ezviz.aiot.safety.device.dto.OnboardDeviceResponse;
import com.ezviz.aiot.safety.device.dto.UpdateDeviceRequest;
import com.ezviz.aiot.safety.device.service.DeviceOnboardingService;
import com.ezviz.aiot.safety.device.service.DeviceService;
import com.ezviz.aiot.safety.device.service.DeviceSyncService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/devices")
public class DeviceController {

    private final DeviceService deviceService;
    private final DeviceSyncService deviceSyncService;
    private final DeviceOnboardingService deviceOnboardingService;

    public DeviceController(DeviceService deviceService, DeviceSyncService deviceSyncService, DeviceOnboardingService deviceOnboardingService) {
        this.deviceService = deviceService;
        this.deviceSyncService = deviceSyncService;
        this.deviceOnboardingService = deviceOnboardingService;
    }

    @GetMapping
    public List<DeviceResponse> listDevices(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String onlineStatus,
            @RequestParam(required = false) Long projectId
    ) {
        return deviceService.listDevices(keyword, onlineStatus, projectId);
    }

    @GetMapping("/{id}")
    public DeviceResponse getDevice(@PathVariable Long id) {
        return deviceService.getDevice(id);
    }

    @PutMapping("/{id}")
    public DeviceResponse updateDevice(@PathVariable Long id, @Valid @RequestBody UpdateDeviceRequest request) {
        return deviceService.updateDevice(id, request);
    }

    @PostMapping("/sync")
    public DeviceSyncResponse syncDevices(@RequestParam(required = false) Long projectId) {
        return deviceSyncService.syncDevices(projectId);
    }

    @PostMapping("/onboard")
    public OnboardDeviceResponse onboardDevice(@Valid @RequestBody OnboardDeviceRequest request, @RequestParam(required = false) Long projectId) {
        return deviceOnboardingService.onboard(request, projectId);
    }

    @DeleteMapping("/{id}")
    public void removeDevice(@PathVariable Long id, @RequestParam(required = false) Long projectId) {
        deviceOnboardingService.removeDevice(id, projectId);
    }

    @GetMapping("/{id}/support")
    public DeviceSupportDto getDeviceSupport(@PathVariable Long id) {
        return (DeviceSupportDto) deviceService.getDeviceSupport(id);
    }

    @GetMapping("/{id}/capabilities")
    public Map<String, Object> getDeviceCapabilities(@PathVariable Long id) {
        JsonNode node = (JsonNode) deviceService.getDeviceCapabilities(id);
        return new ObjectMapper().convertValue(node, new TypeReference<Map<String, Object>>() {});
    }

    @GetMapping("/{id}/status")
    public Map<String, Object> getDeviceStatus(@PathVariable Long id) {
        JsonNode node = (JsonNode) deviceService.getDeviceStatus(id);
        return new ObjectMapper().convertValue(node, new TypeReference<Map<String, Object>>() {});
    }

    @GetMapping("/{id}/version")
    public DeviceVersionDto getDeviceVersion(@PathVariable Long id) {
        return (DeviceVersionDto) deviceService.getDeviceVersion(id);
    }

    @PutMapping("/{id}/channels/{channelNo}")
    public ChannelRenameResponse renameChannel(@PathVariable Long id, @PathVariable Integer channelNo, @RequestBody java.util.Map<String, String> body) {
        return (ChannelRenameResponse) deviceService.renameChannel(id, channelNo, body.get("channelName"));
    }

    @PostMapping("/{id}/authorize/{mode}")
    public AuthorizationResponse authorizeDevice(@PathVariable Long id, @PathVariable String mode) {
        return (AuthorizationResponse) deviceService.authorizeDevice(id, mode);
    }
}
