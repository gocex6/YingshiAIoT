package com.ezviz.aiot.safety.video.service;

import com.ezviz.aiot.safety.common.BusinessException;
import com.ezviz.aiot.safety.config.EzvizProperties;
import com.ezviz.aiot.safety.device.client.EzvizDeviceClient;
import com.ezviz.aiot.safety.security.CurrentUser;
import com.ezviz.aiot.safety.video.client.EzvizMediaClient;
import com.ezviz.aiot.safety.video.dto.PlaybackAddressRequest;
import com.ezviz.aiot.safety.video.dto.PreviewAddressRequest;
import com.ezviz.aiot.safety.audit.service.AuditTrailService;
import com.ezviz.aiot.safety.video.repository.CameraPointRepository;
import com.ezviz.aiot.safety.video.repository.VideoPlaybackRecordRepository;
import com.ezviz.aiot.safety.video.repository.VideoPointProjection;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class VideoServiceTest {

    private final CameraPointRepository cameraPointRepository = mock(CameraPointRepository.class);
    private final VideoPlaybackRecordRepository playbackRecordRepository = mock(VideoPlaybackRecordRepository.class);
    private final EzvizMediaClient mediaClient = mock(EzvizMediaClient.class);
    private final EzvizDeviceClient deviceClient = mock(EzvizDeviceClient.class);
    private final VideoSessionService videoSessionService = new VideoSessionService(mock(CurrentUser.class), mock(AuditTrailService.class));
    private final VideoService videoService = new VideoService(
            cameraPointRepository,
            playbackRecordRepository,
            mediaClient,
            deviceClient,
            new EzvizProperties("https://open.ys7.com", "app-key", "app-secret", "test-token", true, 3, 3, "webhook-secret", "/api/lapp/alarm/list"),
            videoSessionService,
            new ObjectMapper()
    );

    @Test
    void listPointsMapsEnabledVideoPoints() {
        when(cameraPointRepository.findVideoPoints(1L)).thenReturn(List.of(point("ONLINE")));

        var points = videoService.listPoints(1L);

        assertThat(points).hasSize(1);
        assertThat(points.getFirst().pointName()).isEqualTo("A2 Entrance");
        assertThat(points.getFirst().deviceSerial()).isEqualTo("YS-A2-001");
        verify(cameraPointRepository).findVideoPoints(1L);
    }

    @Test
    void getPreviewAddressRejectsOfflineDevice() {
        when(cameraPointRepository.findVideoPoint(1L)).thenReturn(Optional.of(point("OFFLINE")));

        assertThatThrownBy(() -> videoService.getPreviewAddress(new PreviewAddressRequest(1L, 1)))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Device is offline; video address cannot be fetched");
    }

    @Test
    void getPlaybackAddressRejectsInvalidTimeRange() {
        LocalDateTime start = LocalDateTime.of(2026, 5, 7, 15, 0, 0);
        LocalDateTime end = LocalDateTime.of(2026, 5, 7, 14, 0, 0);

        assertThatThrownBy(() -> videoService.getPlaybackAddress(new PlaybackAddressRequest(1L, start, end, 1)))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Start time must be earlier than end time");
    }

    @Test
    void getPointCapabilitiesReturnsPtzAndAccessCodeFlags() {
        when(cameraPointRepository.findVideoPoint(1L)).thenReturn(Optional.of(point("ONLINE", "PTZ_CAMERA", "{\"encrypt\":true}", "ONLINE")));

        var capabilities = videoService.getPointCapabilities(1L);

        assertThat(capabilities.supportsPtz()).isTrue();
        assertThat(capabilities.requiresAccessCode()).isTrue();
        assertThat(capabilities.accessCodeStatus()).isEqualTo("MISSING");
    }

    private VideoPointProjection point(String onlineStatus) {
        return point(onlineStatus, "CAMERA", null, "ONLINE");
    }

    private VideoPointProjection point(String onlineStatus, String deviceType, String capabilityJson, String channelStatus) {
        return new VideoPointProjection() {
            @Override
            public Long getPointId() {
                return 1L;
            }

            @Override
            public Long getProjectId() {
                return 1L;
            }

            @Override
            public String getPointName() {
                return "A2 Entrance";
            }

            @Override
            public Long getDeviceId() {
                return 1L;
            }

            @Override
            public String getDeviceSerial() {
                return "YS-A2-001";
            }

            @Override
            public String getDeviceName() {
                return "A2 Entrance Camera";
            }

            @Override
            public String getDeviceType() {
                return deviceType;
            }

            @Override
            public Integer getChannelNo() {
                return 1;
            }

            @Override
            public String getChannelStatus() {
                return channelStatus;
            }

            @Override
            public String getAreaName() {
                return "Main Construction Area A2";
            }

            @Override
            public String getOnlineStatus() {
                return onlineStatus;
            }

            @Override
            public String getRiskType() {
                return "PERSON_SAFETY";
            }

            @Override
            public String getCapabilityJson() {
                return capabilityJson;
            }
        };
    }
}
