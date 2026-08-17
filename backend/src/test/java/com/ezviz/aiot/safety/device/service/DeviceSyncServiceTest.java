package com.ezviz.aiot.safety.device.service;

import com.ezviz.aiot.safety.common.BusinessException;
import com.ezviz.aiot.safety.device.client.EzvizApiException;
import com.ezviz.aiot.safety.device.client.EzvizDeviceClient;
import com.ezviz.aiot.safety.device.dto.EzvizDeviceItem;
import com.ezviz.aiot.safety.device.entity.DeviceEntity;
import com.ezviz.aiot.safety.device.repository.DeviceRepository;
import com.ezviz.aiot.safety.security.CurrentUser;
import com.ezviz.aiot.safety.video.repository.CameraPointRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DeviceSyncServiceTest {

    private final DeviceRepository deviceRepository = mock(DeviceRepository.class);
    private final CameraPointRepository cameraPointRepository = mock(CameraPointRepository.class);
    private final EzvizDeviceClient deviceClient = mock(EzvizDeviceClient.class);
    private final CurrentUser currentUser = mock(CurrentUser.class);
    private final DeviceSyncService deviceSyncService = new DeviceSyncService(deviceRepository, cameraPointRepository, deviceClient, currentUser);

    @Test
    void syncDevicesCreatesAndUpdatesByDeviceSerial() {
        EzvizDeviceItem newItem = new EzvizDeviceItem("YS-NEW-001", "新设备", "CAMERA", "C6C", "ONLINE", 1, "[\"PREVIEW\"]");
        EzvizDeviceItem existingItem = new EzvizDeviceItem("YS-OLD-001", "旧设备新名称", "CAMERA", "C6N", "OFFLINE", 1, null);
        DeviceEntity existing = new DeviceEntity();
        existing.setId(10L);
        existing.setProjectId(1L);
        existing.setDeviceSerial("YS-OLD-001");
        existing.setDeviceName("旧设备");
        existing.setDeviceType("CAMERA");
        existing.setOnlineStatus("ONLINE");
        existing.setChannelCount(1);

        when(deviceClient.listDevices(0, 50)).thenReturn(List.of(newItem, existingItem));
        when(deviceClient.listDevices(1, 50)).thenReturn(List.of());
        when(deviceClient.listCameras(any(), any(Integer.class), any(Integer.class))).thenReturn(List.of());
        when(cameraPointRepository.findDefaultAreaId(1L)).thenReturn(Optional.of(1L));
        when(deviceRepository.findByDeviceSerialAndDeletedAtIsNull("YS-NEW-001")).thenReturn(Optional.empty());
        when(deviceRepository.findByDeviceSerialAndDeletedAtIsNull("YS-OLD-001")).thenReturn(Optional.of(existing));
        when(deviceRepository.save(any(DeviceEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = deviceSyncService.syncDevices(1L);

        assertThat(response.created()).isEqualTo(1);
        assertThat(response.updated()).isEqualTo(1);
        assertThat(response.failed()).isZero();

        ArgumentCaptor<DeviceEntity> captor = ArgumentCaptor.forClass(DeviceEntity.class);
        verify(deviceRepository, times(2)).save(captor.capture());
        assertThat(captor.getAllValues()).extracting(DeviceEntity::getDeviceSerial)
                .containsExactly("YS-NEW-001", "YS-OLD-001");
    }

    @Test
    void syncDevicesConvertsEzvizFailureToBusinessException() {
        when(deviceClient.listDevices(0, 50)).thenThrow(new EzvizApiException("EZVIZ_ACCESS_TOKEN is not configured"));

        assertThatThrownBy(() -> deviceSyncService.syncDevices(1L))
                .isInstanceOf(BusinessException.class)
                .hasMessage("EZVIZ_ACCESS_TOKEN is not configured");
    }
}
