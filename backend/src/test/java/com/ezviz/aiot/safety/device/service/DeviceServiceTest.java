package com.ezviz.aiot.safety.device.service;

import com.ezviz.aiot.safety.common.BusinessException;
import com.ezviz.aiot.safety.device.dto.UpdateDeviceRequest;
import com.ezviz.aiot.safety.device.entity.DeviceEntity;
import com.ezviz.aiot.safety.device.client.EzvizDeviceClient;
import com.ezviz.aiot.safety.device.repository.DeviceRepository;
import com.ezviz.aiot.safety.video.repository.CameraPointRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DeviceServiceTest {

    private final DeviceRepository deviceRepository = mock(DeviceRepository.class);
    private final DeviceCapabilityService capabilityService = mock(DeviceCapabilityService.class);
    private final EzvizDeviceClient deviceClient = mock(EzvizDeviceClient.class);
    private final CameraPointRepository cameraPointRepository = mock(CameraPointRepository.class);
    private final DeviceService deviceService = new DeviceService(deviceRepository, capabilityService, deviceClient, cameraPointRepository);

    @Test
    void listDevicesUsesSpecificationAndMapsResponses() {
        DeviceEntity device = device(1L, "YS-A2-001", "A2入口枪机");
        when(deviceRepository.findAll(any(Specification.class))).thenReturn(List.of(device));

        var responses = deviceService.listDevices("A2", "online", 1L);

        assertThat(responses).hasSize(1);
        assertThat(responses.getFirst().deviceSerial()).isEqualTo("YS-A2-001");
        assertThat(responses.getFirst().deviceName()).isEqualTo("A2入口枪机");
        verify(deviceRepository).findAll(any(Specification.class));
    }

    @Test
    void getDeviceThrowsWhenDeviceIsMissingOrSoftDeleted() {
        when(deviceRepository.findByIdAndDeletedAtIsNull(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> deviceService.getDevice(99L))
                .isInstanceOf(BusinessException.class)
                .hasMessage("设备不存在");
    }

    @Test
    void updateDeviceUpdatesOnlyAllowedFields() {
        DeviceEntity device = device(1L, "YS-A2-001", "旧名称");
        when(deviceRepository.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(device));
        when(deviceRepository.save(any(DeviceEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = deviceService.updateDevice(1L, new UpdateDeviceRequest(" 新名称 ", " A2入口 ", " 重点点位 "));

        assertThat(response.deviceName()).isEqualTo("新名称");
        assertThat(response.location()).isEqualTo("A2入口");
        assertThat(response.remark()).isEqualTo("重点点位");

        ArgumentCaptor<DeviceEntity> captor = ArgumentCaptor.forClass(DeviceEntity.class);
        verify(deviceRepository).save(captor.capture());
        assertThat(captor.getValue().getDeviceSerial()).isEqualTo("YS-A2-001");
    }

    @Test
    void updateDeviceRejectsBlankName() {
        assertThatThrownBy(() -> deviceService.updateDevice(1L, new UpdateDeviceRequest(" ", "A2入口", "备注")))
                .isInstanceOf(BusinessException.class)
                .hasMessage("设备名称不能为空");
    }

    private DeviceEntity device(Long id, String serial, String name) {
        DeviceEntity device = new DeviceEntity();
        device.setId(id);
        device.setProjectId(1L);
        device.setDeviceSerial(serial);
        device.setDeviceName(name);
        device.setDeviceType("CAMERA");
        device.setOnlineStatus("ONLINE");
        device.setChannelCount(1);
        return device;
    }
}
