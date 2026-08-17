package com.ezviz.aiot.safety.video.service;

import com.ezviz.aiot.safety.audit.service.AuditTrailService;
import com.ezviz.aiot.safety.common.BusinessException;
import com.ezviz.aiot.safety.video.client.EzvizMediaClient;
import com.ezviz.aiot.safety.security.CurrentUser;
import com.ezviz.aiot.safety.video.dto.PointCapabilityResponse;
import com.ezviz.aiot.safety.video.dto.PtzCommandRequest;
import com.ezviz.aiot.safety.video.repository.PtzPresetRepository;
import com.ezviz.aiot.safety.video.repository.VideoPointProjection;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PtzServiceTest {

    private final VideoService videoService = mock(VideoService.class);
    private final EzvizMediaClient mediaClient = mock(EzvizMediaClient.class);
    private final AuditTrailService auditTrailService = mock(AuditTrailService.class);
    private final CurrentUser currentUser = mock(CurrentUser.class);
    private final PtzPresetRepository presetRepository = mock(PtzPresetRepository.class);
    private final PtzService ptzService = new PtzService(videoService, mediaClient, auditTrailService, currentUser, presetRepository);

    @Test
    void startRejectsNonPtzDevices() {
        when(videoService.findPointProjection(1L)).thenReturn(point("ONLINE", "CAMERA", "ONLINE"));
        when(videoService.getPointCapabilities(1L)).thenReturn(new PointCapabilityResponse(1L, "A2", "YS-1", 1, "ONLINE", "ONLINE", "CAMERA", true, false, false, "NOT_REQUIRED"));

        assertThatThrownBy(() -> ptzService.start(new PtzCommandRequest(1L, "UP", 2)))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("does not support PTZ");
    }

    @Test
    void startCallsEzvizClientForControllablePoint() {
        when(videoService.findPointProjection(1L)).thenReturn(point("ONLINE", "PTZ_CAMERA", "ONLINE"));
        when(videoService.getPointCapabilities(1L)).thenReturn(new PointCapabilityResponse(1L, "A2", "YS-1", 1, "ONLINE", "ONLINE", "PTZ_CAMERA", true, true, false, "NOT_REQUIRED"));

        ptzService.start(new PtzCommandRequest(1L, "UP", 3));

        verify(mediaClient).startPtz("YS-1", 1, "UP", 3);
    }

    private VideoPointProjection point(String onlineStatus, String deviceType, String channelStatus) {
        return new VideoPointProjection() {
            @Override public Long getPointId() { return 1L; }
            @Override public Long getProjectId() { return 1L; }
            @Override public String getPointName() { return "A2"; }
            @Override public Long getDeviceId() { return 1L; }
            @Override public String getDeviceSerial() { return "YS-1"; }
            @Override public String getDeviceName() { return "A2 Camera"; }
            @Override public String getDeviceType() { return deviceType; }
            @Override public Integer getChannelNo() { return 1; }
            @Override public String getChannelStatus() { return channelStatus; }
            @Override public String getAreaName() { return "Area"; }
            @Override public String getOnlineStatus() { return onlineStatus; }
            @Override public String getRiskType() { return "GENERAL"; }
            @Override public String getCapabilityJson() { return null; }
        };
    }
}
