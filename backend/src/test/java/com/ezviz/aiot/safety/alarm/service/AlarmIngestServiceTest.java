package com.ezviz.aiot.safety.alarm.service;

import com.ezviz.aiot.safety.alarm.entity.AiEventEntity;
import com.ezviz.aiot.safety.alarm.entity.AlarmEntity;
import com.ezviz.aiot.safety.alarm.entity.AlarmEventEntity;
import com.ezviz.aiot.safety.alarm.entity.DisposalTaskEntity;
import com.ezviz.aiot.safety.alarm.repository.AiEventRepository;
import com.ezviz.aiot.safety.alarm.repository.AlarmEntityRepository;
import com.ezviz.aiot.safety.alarm.repository.AlarmEventRepository;
import com.ezviz.aiot.safety.alarm.repository.AlarmRuleProjection;
import com.ezviz.aiot.safety.alarm.repository.AlarmRawRepository;
import com.ezviz.aiot.safety.alarm.repository.AlarmRuleRepository;
import com.ezviz.aiot.safety.alarm.repository.DisposalLogRepository;
import com.ezviz.aiot.safety.alarm.repository.DisposalTaskRepository;
import com.ezviz.aiot.safety.alarm.repository.EventEvidenceRepository;
import com.ezviz.aiot.safety.device.entity.DeviceEntity;
import com.ezviz.aiot.safety.device.repository.DeviceRepository;
import com.ezviz.aiot.safety.ezviz.entity.EzvizAlarmTypeMappingEntity;
import com.ezviz.aiot.safety.ezviz.service.EzvizAlarmTypeMappingService;
import com.ezviz.aiot.safety.notification.service.NotificationService;
import com.ezviz.aiot.safety.video.entity.CameraPointEntity;
import com.ezviz.aiot.safety.video.repository.CameraPointRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AlarmIngestServiceTest {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final AlarmEventRepository alarmEventRepository = mock(AlarmEventRepository.class);
    private final DeviceRepository deviceRepository = mock(DeviceRepository.class);
    private final CameraPointRepository cameraPointRepository = mock(CameraPointRepository.class);
    private final AlarmRuleRepository alarmRuleRepository = mock(AlarmRuleRepository.class);
    private final AiEventRepository aiEventRepository = mock(AiEventRepository.class);
    private final EventEvidenceRepository evidenceRepository = mock(EventEvidenceRepository.class);
    private final AlarmEntityRepository alarmRepository = mock(AlarmEntityRepository.class);
    private final DisposalTaskRepository taskRepository = mock(DisposalTaskRepository.class);
    private final DisposalLogRepository logRepository = mock(DisposalLogRepository.class);
    private final EzvizAlarmTypeMappingService mappingService = mock(EzvizAlarmTypeMappingService.class);
    private final NotificationService notificationService = mock(NotificationService.class);
    private final AlarmRawRepository alarmRawRepository = mock(AlarmRawRepository.class);
    private final AlarmIngestService service = new AlarmIngestService(
            objectMapper,
            alarmEventRepository,
            deviceRepository,
            cameraPointRepository,
            alarmRuleRepository,
            aiEventRepository,
            evidenceRepository,
            alarmRepository,
            taskRepository,
            logRepository,
            mappingService,
            notificationService,
            alarmRawRepository
    );

    @Test
    void ingestProcessesMatchedPayload() throws Exception {
        DeviceEntity device = new DeviceEntity();
        device.setId(1L);
        device.setDeviceSerial("YS-A2-001");
        CameraPointEntity point = mock(CameraPointEntity.class);
        when(point.getId()).thenReturn(2L);
        when(point.getAreaId()).thenReturn(3L);
        when(point.getPointName()).thenReturn("A2 Entrance");
        AlarmRuleProjection rule = mock(AlarmRuleProjection.class);
        when(rule.getId()).thenReturn(4L);
        when(rule.getAlarmLevel()).thenReturn("IMPORTANT");

        when(alarmEventRepository.save(any(AlarmEventEntity.class))).thenAnswer(invocation -> {
            AlarmEventEntity entity = invocation.getArgument(0);
            if (entity.getId() == null) {
                entity.setId(10L);
            }
            return entity;
        });
        when(deviceRepository.findByDeviceSerialAndDeletedAtIsNull("YS-A2-001")).thenReturn(Optional.of(device));
        when(mappingService.findEnabled("HELMET")).thenReturn(Optional.of(mapping("HELMET", "IMPORTANT")));
        when(cameraPointRepository.findFirstByDeviceIdAndChannelNoAndDeletedAtIsNullOrderByIdAsc(1L, 1)).thenReturn(Optional.of(point));
        when(alarmRuleRepository.findEnabledRule(1L, "HELMET")).thenReturn(Optional.of(rule));
        when(aiEventRepository.save(any(AiEventEntity.class))).thenAnswer(invocation -> {
            AiEventEntity entity = invocation.getArgument(0);
            entity.setId(20L);
            return entity;
        });
        when(alarmRepository.save(any(AlarmEntity.class))).thenAnswer(invocation -> {
            AlarmEntity entity = invocation.getArgument(0);
            entity.setId(30L);
            return entity;
        });
        when(taskRepository.save(any(DisposalTaskEntity.class))).thenAnswer(invocation -> {
            DisposalTaskEntity entity = invocation.getArgument(0);
            entity.setId(40L);
            return entity;
        });

        var response = service.ingest(objectMapper.readTree("""
                {
                  "alarmId": "ezviz-1",
                  "deviceSerial": "YS-A2-001",
                  "channelNo": 1,
                  "alarmType": "HELMET",
                  "alarmTime": "2026-05-08 10:00:00",
                  "picUrl": "https://example.local/a.jpg"
                }
                """), "WEBHOOK", 1L);

        assertThat(response.status()).isEqualTo("PROCESSED");
        assertThat(response.alarmId()).isEqualTo(30L);
        verify(aiEventRepository).save(any(AiEventEntity.class));
        verify(alarmRepository).save(any(AlarmEntity.class));
        verify(taskRepository).save(any(DisposalTaskEntity.class));
    }

    @Test
    void ingestReturnsDuplicateWhenSourceAlarmAlreadyExists() throws Exception {
        AlarmEventEntity existing = new AlarmEventEntity();
        existing.setId(1L);
        existing.setAlarmId(2L);
        when(alarmEventRepository.findBySourceAndSourceAlarmIdAndDeletedAtIsNull("WEBHOOK", "ezviz-1")).thenReturn(Optional.of(existing));

        var response = service.ingest(objectMapper.readTree("{\"alarmId\":\"ezviz-1\"}"), "WEBHOOK", 1L);

        assertThat(response.status()).isEqualTo("DUPLICATE");
        assertThat(response.alarmId()).isEqualTo(2L);
        verify(alarmRepository, never()).save(any());
    }

    @Test
    void ingestStoresUnmatchedPayloadWhenDeviceIsMissing() throws Exception {
        when(alarmEventRepository.save(any(AlarmEventEntity.class))).thenAnswer(invocation -> {
            AlarmEventEntity entity = invocation.getArgument(0);
            entity.setId(1L);
            return entity;
        });
        when(deviceRepository.findByDeviceSerialAndDeletedAtIsNull("UNKNOWN")).thenReturn(Optional.empty());
        when(mappingService.findEnabled("SMOKE_FIRE")).thenReturn(Optional.of(mapping("SMOKE_FIRE", "CRITICAL")));

        var response = service.ingest(objectMapper.readTree("""
                {"deviceSerial":"UNKNOWN","alarmType":"SMOKE_FIRE"}
                """), "WEBHOOK", 1L);

        assertThat(response.status()).isEqualTo("UNMATCHED");
        verify(alarmEventRepository, times(2)).save(any(AlarmEventEntity.class));
        verify(alarmRepository, never()).save(any());
    }

    private EzvizAlarmTypeMappingEntity mapping(String mappedType, String level) {
        EzvizAlarmTypeMappingEntity mapping = new EzvizAlarmTypeMappingEntity();
        mapping.setExternalType(mappedType);
        mapping.setExternalName(mappedType);
        mapping.setMappedEventType(mappedType);
        mapping.setAlarmLevel(level);
        mapping.setEnabled(true);
        return mapping;
    }
}
