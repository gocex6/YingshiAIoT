package com.ezviz.aiot.safety.device.service;

import com.ezviz.aiot.safety.common.BusinessException;
import com.ezviz.aiot.safety.device.client.EzvizDeviceClient;
import com.ezviz.aiot.safety.device.entity.DeviceEntity;
import com.ezviz.aiot.safety.device.repository.DeviceRepository;
import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class DeviceCapabilityService {

    private static final Logger log = LoggerFactory.getLogger(DeviceCapabilityService.class);
    private static final long CACHE_TTL_MS = 5 * 60 * 1000;

    private final DeviceRepository deviceRepository;
    private final EzvizDeviceClient deviceClient;
    private final Map<String, CacheEntry<JsonNode>> capabilityCache = new ConcurrentHashMap<>();
    private final Map<String, CacheEntry<JsonNode>> statusCache = new ConcurrentHashMap<>();

    public DeviceCapabilityService(DeviceRepository deviceRepository, EzvizDeviceClient deviceClient) {
        this.deviceRepository = deviceRepository;
        this.deviceClient = deviceClient;
    }

    public JsonNode getCapabilities(Long deviceId) {
        DeviceEntity device = findDevice(deviceId);
        String key = device.getDeviceSerial();
        CacheEntry<JsonNode> cached = capabilityCache.get(key);
        if (cached != null && !cached.isExpired()) return cached.value;
        JsonNode result = deviceClient.getDeviceCapacity(device.getDeviceSerial());
        capabilityCache.put(key, new CacheEntry<>(result));
        return result;
    }

    public JsonNode getStatus(Long deviceId) {
        DeviceEntity device = findDevice(deviceId);
        String key = device.getDeviceSerial() + "-" + 1;
        CacheEntry<JsonNode> cached = statusCache.get(key);
        if (cached != null && !cached.isExpired()) return cached.value;
        var status = deviceClient.getDeviceStatus(device.getDeviceSerial(), 1);
        JsonNode result;
        try {
            result = new com.fasterxml.jackson.databind.ObjectMapper().valueToTree(status);
        } catch (Exception e) {
            log.warn("Failed to serialize device status, deviceSerial={}", device.getDeviceSerial(), e);
            result = null;
        }
        statusCache.put(key, new CacheEntry<>(result));
        return result;
    }

    public void invalidateCache(Long deviceId) {
        DeviceEntity device = findDevice(deviceId);
        String serial = device.getDeviceSerial();
        capabilityCache.remove(serial);
        statusCache.remove(serial + "-1");
        log.debug("Invalidated capability/status cache for device {}", serial);
    }

    private DeviceEntity findDevice(Long deviceId) {
        return deviceRepository.findByIdAndDeletedAtIsNull(deviceId)
                .orElseThrow(() -> new BusinessException("DEVICE_NOT_FOUND", "Device not found", HttpStatus.NOT_FOUND));
    }

    private static class CacheEntry<T> {
        final T value;
        final long createdAt;

        CacheEntry(T value) {
            this.value = value;
            this.createdAt = System.currentTimeMillis();
        }

        boolean isExpired() {
            return System.currentTimeMillis() - createdAt > CACHE_TTL_MS;
        }
    }
}
