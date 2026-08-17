package com.ezviz.aiot.safety.live.service;

import com.ezviz.aiot.safety.audit.service.AuditTrailService;
import com.ezviz.aiot.safety.live.client.EzvizLiveClient;
import com.ezviz.aiot.safety.live.dto.LiveStreamCreateRequest;
import com.ezviz.aiot.safety.live.dto.LiveStreamResponse;
import com.ezviz.aiot.safety.security.CurrentUser;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LiveStreamService {

    private final EzvizLiveClient liveClient;
    private final AuditTrailService auditTrailService;
    private final CurrentUser currentUser;

    public LiveStreamService(EzvizLiveClient liveClient, AuditTrailService auditTrailService, CurrentUser currentUser) {
        this.liveClient = liveClient;
        this.auditTrailService = auditTrailService;
        this.currentUser = currentUser;
    }

    public String createStream(LiveStreamCreateRequest request) {
        String streamId = liveClient.createStream(
                request.deviceSerial(), request.channelNo() > 0 ? request.channelNo() : 1,
                request.startTime(), request.endTime(), request.accessType() > 0 ? request.accessType() : 1);
        auditTrailService.record(1L, currentUser.userIdOrNull(), "LIVE_STREAM", "CREATE",
                "Created live stream " + streamId + " for device " + request.deviceSerial(), null, "SUCCESS");
        return streamId;
    }

    public void updateStream(String streamId, String startTime, String endTime) {
        liveClient.updateStream(streamId, startTime, endTime);
        auditTrailService.record(1L, currentUser.userIdOrNull(), "LIVE_STREAM", "UPDATE",
                "Updated live stream " + streamId, null, "SUCCESS");
    }

    public void deleteStream(String streamId) {
        liveClient.deleteStream(streamId);
        auditTrailService.record(1L, currentUser.userIdOrNull(), "LIVE_STREAM", "DELETE",
                "Deleted live stream " + streamId, null, "SUCCESS");
    }

    public void changeStatus(String streamId, int status) {
        liveClient.changeStreamStatus(streamId, status);
    }

    public String getStreamAddress(String streamId, int protocol, int quality) {
        return liveClient.getStreamAddress(streamId, protocol, quality);
    }

    public List<LiveStreamResponse> listStreams(String deviceSerial, int page, int size, Integer accessType, Integer status) {
        return liveClient.listStreams(deviceSerial, page, size, accessType, status);
    }

    public JsonNode getTrafficTotal() {
        return liveClient.getTrafficTotal();
    }

    public JsonNode getTrafficDailyDetail(String startTime, String endTime, int page, int size) {
        return liveClient.getTrafficDailyDetail(startTime, endTime, page, size);
    }

    public JsonNode getTrafficDayDetail(String flowTime, int page, int size) {
        return liveClient.getTrafficDayDetail(flowTime, page, size);
    }

    public JsonNode getTrafficDeviceDetail(String deviceSerial, String startTime, String endTime, int page, int size) {
        return liveClient.getTrafficDeviceDetail(deviceSerial, startTime, endTime, page, size);
    }

    public JsonNode getLiveLimit(String liveType) {
        return liveClient.getLiveLimit(liveType);
    }

    public JsonNode queryCloudRecords(String deviceSerial, int channelNo, String startTime, String endTime) {
        return liveClient.queryCloudRecords(deviceSerial, channelNo, startTime, endTime);
    }

    public JsonNode queryLocalRecords(String deviceSerial, int channelNo, String startTime, String endTime) {
        return liveClient.queryLocalRecords(deviceSerial, channelNo, startTime, endTime);
    }

    public JsonNode listPushRecords(String streamId, String startTime, String endTime, int page, int size) {
        return liveClient.listPushRecords(streamId, startTime, endTime, page, size);
    }

    public void invalidateAddress(String deviceSerial, String urlId) {
        liveClient.invalidateAddress(deviceSerial, urlId);
    }

    public int queryEncodeFormat(String deviceSerial, int channelNo, int streamType) {
        return liveClient.queryEncodeFormat(deviceSerial, channelNo, streamType);
    }

    public void switchEncodeFormat(String deviceSerial, int channelNo, String encodeType) {
        liveClient.switchEncodeFormat(deviceSerial, channelNo, encodeType);
    }

    public boolean queryAacSupport(String deviceSerial, int channelNo) {
        return liveClient.queryAacSupport(deviceSerial, channelNo);
    }

    public void setAacTranscode(String deviceSerial, int channelNo, boolean enable) {
        liveClient.setAacTranscode(deviceSerial, channelNo, enable);
    }

    public void updateLimit(java.util.Map<String, Object> body) {
        liveClient.updateLimit(body);
    }
}
