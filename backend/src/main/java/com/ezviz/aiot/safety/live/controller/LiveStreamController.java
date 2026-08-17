package com.ezviz.aiot.safety.live.controller;

import com.ezviz.aiot.safety.live.dto.LiveStreamCreateRequest;
import com.ezviz.aiot.safety.live.dto.LiveStreamResponse;
import com.ezviz.aiot.safety.live.service.LiveStreamService;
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

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/live")
public class LiveStreamController {

    private final LiveStreamService liveStreamService;

    public LiveStreamController(LiveStreamService liveStreamService) {
        this.liveStreamService = liveStreamService;
    }

    @PostMapping("/streams")
    public String createStream(@Valid @RequestBody LiveStreamCreateRequest request) {
        return liveStreamService.createStream(request);
    }

    @PutMapping("/streams/{streamId}")
    public void updateStream(@PathVariable String streamId, @RequestParam String startTime, @RequestParam String endTime) {
        liveStreamService.updateStream(streamId, startTime, endTime);
    }

    @DeleteMapping("/streams/{streamId}")
    public void deleteStream(@PathVariable String streamId) {
        liveStreamService.deleteStream(streamId);
    }

    @PutMapping("/streams/{streamId}/status")
    public void changeStatus(@PathVariable String streamId, @RequestParam int status) {
        liveStreamService.changeStatus(streamId, status);
    }

    @GetMapping("/streams/{streamId}/address")
    public String getStreamAddress(@PathVariable String streamId, @RequestParam(defaultValue = "1") int protocol, @RequestParam(defaultValue = "1") int quality) {
        return liveStreamService.getStreamAddress(streamId, protocol, quality);
    }

    @GetMapping("/streams")
    public List<LiveStreamResponse> listStreams(
            @RequestParam(required = false) String deviceSerial,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Integer accessType,
            @RequestParam(required = false) Integer status) {
        return liveStreamService.listStreams(deviceSerial, page, size, accessType, status);
    }

    @GetMapping("/traffic/total")
    public Map<String, Object> getTrafficTotal() {
        return nodeToMap(liveStreamService.getTrafficTotal());
    }

    @GetMapping("/traffic/daily")
    public Map<String, Object> getTrafficDaily(@RequestParam String startTime, @RequestParam String endTime, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return nodeToMap(liveStreamService.getTrafficDailyDetail(startTime, endTime, page, size));
    }

    @GetMapping("/traffic/day")
    public Map<String, Object> getTrafficDay(@RequestParam String flowTime, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return nodeToMap(liveStreamService.getTrafficDayDetail(flowTime, page, size));
    }

    @GetMapping("/traffic/device/{deviceSerial}")
    public Map<String, Object> getTrafficDevice(@PathVariable String deviceSerial, @RequestParam String startTime, @RequestParam String endTime, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return nodeToMap(liveStreamService.getTrafficDeviceDetail(deviceSerial, startTime, endTime, page, size));
    }

    @GetMapping("/limit")
    public Map<String, Object> getLiveLimit(@RequestParam(defaultValue = "VTDU") String liveType) {
        return nodeToMap(liveStreamService.getLiveLimit(liveType));
    }

    @GetMapping("/records/cloud")
    public Object queryCloudRecords(@RequestParam String deviceSerial, @RequestParam(defaultValue = "1") int channelNo, @RequestParam String startTime, @RequestParam String endTime) {
        JsonNode data = liveStreamService.queryCloudRecords(deviceSerial, channelNo, startTime, endTime);
        return nodeToResponse(data);
    }

    @GetMapping("/records/local")
    public Object queryLocalRecords(@RequestParam String deviceSerial, @RequestParam(defaultValue = "1") int channelNo, @RequestParam String startTime, @RequestParam String endTime) {
        JsonNode data = liveStreamService.queryLocalRecords(deviceSerial, channelNo, startTime, endTime);
        return nodeToResponse(data);
    }

    @GetMapping("/streams/{streamId}/records")
    public Map<String, Object> listPushRecords(@PathVariable String streamId, @RequestParam String startTime, @RequestParam String endTime, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return nodeToMap(liveStreamService.listPushRecords(streamId, startTime, endTime, page, size));
    }

    private Object nodeToResponse(JsonNode node) {
        if (node == null || node.isMissingNode()) return List.of();
        if (node.isArray()) {
            return new ObjectMapper().convertValue(node, new TypeReference<List<Map<String, Object>>>() {});
        }
        return new ObjectMapper().convertValue(node, new TypeReference<Map<String, Object>>() {});
    }

    private Map<String, Object> nodeToMap(JsonNode node) {
        if (node == null || node.isMissingNode()) return Map.of();
        if (node.isArray()) {
            return Map.of("records", new ObjectMapper().convertValue(node, new TypeReference<List<Map<String, Object>>>() {}));
        }
        return new ObjectMapper().convertValue(node, new TypeReference<Map<String, Object>>() {});
    }

    @PutMapping("/limit")
    public void updateLiveLimit(@RequestBody java.util.Map<String, Object> body) {
        liveStreamService.updateLimit(body);
    }

    @PostMapping("/address/disable")
    public void invalidateAddress(@RequestParam String deviceSerial, @RequestParam String urlId) {
        liveStreamService.invalidateAddress(deviceSerial, urlId);
    }

    @GetMapping("/encode/{deviceSerial}")
    public Map<String, Object> queryEncodeFormat(@PathVariable String deviceSerial, @RequestParam(defaultValue = "1") int channelNo, @RequestParam(defaultValue = "1") int streamType) {
        int videoCode = liveStreamService.queryEncodeFormat(deviceSerial, channelNo, streamType);
        return Map.of("videoCode", videoCode);
    }

    @PutMapping("/encode/{deviceSerial}")
    public void switchEncodeFormat(@PathVariable String deviceSerial, @RequestParam(defaultValue = "1") int channelNo, @RequestParam String encodeType) {
        liveStreamService.switchEncodeFormat(deviceSerial, channelNo, encodeType);
    }

    @GetMapping("/audio/aac/{deviceSerial}")
    public boolean queryAacSupport(@PathVariable String deviceSerial, @RequestParam(defaultValue = "1") int channelNo) {
        return liveStreamService.queryAacSupport(deviceSerial, channelNo);
    }

    @PostMapping("/audio/aac/{deviceSerial}")
    public void setAacTranscode(@PathVariable String deviceSerial, @RequestParam(defaultValue = "1") int channelNo, @RequestParam(defaultValue = "1") int enable) {
        liveStreamService.setAacTranscode(deviceSerial, channelNo, enable == 1);
    }
}
