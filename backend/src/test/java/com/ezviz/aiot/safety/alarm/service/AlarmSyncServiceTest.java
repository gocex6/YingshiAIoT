package com.ezviz.aiot.safety.alarm.service;

import com.ezviz.aiot.safety.common.BusinessException;
import com.ezviz.aiot.safety.device.client.EzvizApiException;
import com.ezviz.aiot.safety.alarm.client.EzvizAlarmClient;
import com.ezviz.aiot.safety.security.CurrentUser;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AlarmSyncServiceTest {

    private final EzvizAlarmClient alarmClient = mock(EzvizAlarmClient.class);
    private final AlarmIngestService ingestService = mock(AlarmIngestService.class);
    private final CurrentUser currentUser = mock(CurrentUser.class);
    private final AlarmSyncService syncService = new AlarmSyncService(alarmClient, ingestService, currentUser);

    @Test
    void syncReturnsZeroCountsWhenEzvizHasNoAlarms() {
        when(alarmClient.listAlarms(0, 50, null, null)).thenReturn(List.of());

        var response = syncService.sync(1L, null, null);

        assertThat(response.processed()).isZero();
        assertThat(response.duplicates()).isZero();
        assertThat(response.unmatched()).isZero();
        assertThat(response.failed()).isZero();
    }

    @Test
    void syncConvertsEzvizFailureToBusinessException() {
        when(alarmClient.listAlarms(0, 50, null, null)).thenThrow(new EzvizApiException("EZVIZ_ACCESS_TOKEN is not configured"));

        assertThatThrownBy(() -> syncService.sync(1L, null, null))
                .isInstanceOf(BusinessException.class)
                .hasMessage("EZVIZ_ACCESS_TOKEN is not configured");
    }
}
