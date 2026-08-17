package com.ezviz.aiot.safety.alarm.service;

import com.ezviz.aiot.safety.alarm.dto.AlarmDetailResponse;
import com.ezviz.aiot.safety.alarm.dto.ConfirmAlarmRequest;
import com.ezviz.aiot.safety.alarm.dto.RectifyAlarmRequest;
import com.ezviz.aiot.safety.alarm.entity.AlarmEntity;
import com.ezviz.aiot.safety.alarm.entity.DisposalTaskEntity;
import com.ezviz.aiot.safety.alarm.entity.HandleRecordEntity;
import com.ezviz.aiot.safety.alarm.repository.AlarmEntityRepository;
import com.ezviz.aiot.safety.alarm.repository.DisposalLogRepository;
import com.ezviz.aiot.safety.alarm.repository.DisposalTaskRepository;
import com.ezviz.aiot.safety.alarm.repository.HandleRecordRepository;
import com.ezviz.aiot.safety.audit.service.AuditTrailService;
import com.ezviz.aiot.safety.common.BusinessException;
import com.ezviz.aiot.safety.notification.service.NotificationService;
import com.ezviz.aiot.safety.security.CurrentUser;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AlarmHandleServiceTest {

    private final AlarmEntityRepository alarmRepository = mock(AlarmEntityRepository.class);
    private final DisposalTaskRepository taskRepository = mock(DisposalTaskRepository.class);
    private final DisposalLogRepository logRepository = mock(DisposalLogRepository.class);
    private final HandleRecordRepository handleRecordRepository = mock(HandleRecordRepository.class);
    private final AuditTrailService auditTrailService = mock(AuditTrailService.class);
    private final AlarmQueryService alarmQueryService = mock(AlarmQueryService.class);
    private final NotificationService notificationService = mock(NotificationService.class);
    private final AlarmHandleService service = new AlarmHandleService(
            alarmRepository,
            taskRepository,
            logRepository,
            handleRecordRepository,
            auditTrailService,
            alarmQueryService,
            new ObjectMapper(),
            mock(CurrentUser.class),
            notificationService
    );

    @Test
    void confirmMovesPendingAlarmToProcessingAndWritesRecords() {
        AlarmEntity alarm = alarm("PENDING_CONFIRM");
        DisposalTaskEntity task = task("PENDING_CONFIRM");
        when(alarmRepository.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(alarm));
        when(taskRepository.findFirstByAlarmIdAndDeletedAtIsNullOrderByIdDesc(1L)).thenReturn(Optional.of(task));
        when(alarmQueryService.getAlarmDetail(1L)).thenReturn(mock(AlarmDetailResponse.class));

        service.confirm(1L, new ConfirmAlarmRequest(2L, "现场确认有效"));

        verify(alarmRepository).save(alarm);
        verify(taskRepository).save(task);
        verify(handleRecordRepository).save(any(HandleRecordEntity.class));
        verify(logRepository).save(any());
        verify(auditTrailService).record(eq(1L), eq(2L), eq("ALARM_WORKFLOW"), eq("CONFIRMED"), any(), any(), eq("SUCCESS"));
    }

    @Test
    void closedAlarmCannotBeRectifiedAgain() {
        AlarmEntity alarm = alarm("CLOSED");
        when(alarmRepository.findByIdAndDeletedAtIsNull(1L)).thenReturn(Optional.of(alarm));

        assertThatThrownBy(() -> service.rectify(1L, new RectifyAlarmRequest(2L, "重复整改", List.of())))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Only processing alarms can be rectified");
    }

    private AlarmEntity alarm(String status) {
        AlarmEntity alarm = new AlarmEntity();
        alarm.setId(1L);
        alarm.setProjectId(1L);
        alarm.setAreaId(1L);
        alarm.setDeviceId(1L);
        alarm.setAlarmNo("ALM-1");
        alarm.setAlarmTitle("未佩戴安全帽");
        alarm.setAlarmType("HELMET");
        alarm.setAlarmLevel("IMPORTANT");
        alarm.setAlarmStatus(status);
        alarm.setOccurredAt(LocalDateTime.now());
        return alarm;
    }

    private DisposalTaskEntity task(String status) {
        DisposalTaskEntity task = new DisposalTaskEntity();
        task.setId(10L);
        task.setProjectId(1L);
        task.setAlarmId(1L);
        task.setTaskNo("TASK-1");
        task.setTaskTitle("未佩戴安全帽");
        task.setTaskStatus(status);
        return task;
    }
}
