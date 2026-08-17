package com.ezviz.aiot.safety.dashboard.service;

import com.ezviz.aiot.safety.security.CurrentUser;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import org.junit.jupiter.api.Test;

import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DashboardServiceTest {

    private final EntityManager entityManager = mock(EntityManager.class);
    private final CurrentUser currentUser = mock(CurrentUser.class);
    private final DashboardService service = new DashboardService(entityManager, false, currentUser);

    @Test
    void summaryUsesMockDataWhenRequested() {
        var response = service.getSummary(1L, true);

        assertThat(response.todayAlarmCount()).isEqualTo(38);
        assertThat(response.pendingCount()).isEqualTo(12);
        assertThat(response.onlineDeviceCount()).isEqualTo(145);
        assertThat(response.totalDeviceCount()).isEqualTo(150);
    }

    @Test
    void alarmTrendFillsMissingDatesWithZero() {
        Query query = queryReturning(Collections.singletonList(new Object[]{
                Date.valueOf(LocalDate.now().minusDays(5)),
                7,
                2,
                4
        }));
        when(entityManager.createNativeQuery(anyString())).thenReturn(query);

        var response = service.getAlarmTrend(1L, 7, false);

        assertThat(response).hasSize(7);
        assertThat(response.get(0).alarmCount()).isZero();
        assertThat(response.get(1).alarmCount()).isEqualTo(7);
        assertThat(response.get(1).criticalCount()).isEqualTo(2);
    }

    @Test
    void alarmTypeDistributionCalculatesRatio() {
        Query query = queryReturning(List.of(
                new Object[]{"HELMET", 30},
                new Object[]{"SMOKE_FIRE", 20}
        ));
        when(entityManager.createNativeQuery(anyString())).thenReturn(query);

        var response = service.getAlarmTypeDistribution(1L, false);

        assertThat(response).hasSize(2);
        assertThat(response.get(0).alarmTypeName()).isEqualTo("安全帽识别");
        assertThat(response.get(0).ratio()).isEqualTo(60.0);
        assertThat(response.get(1).ratio()).isEqualTo(40.0);
    }

    @Test
    void deviceRiskRankingMapsLevelAndDateTime() {
        Query query = queryReturning(Collections.singletonList(new Object[]{
                1,
                "A2入口枪机",
                "主体施工区",
                16,
                4,
                1,
                Timestamp.valueOf(LocalDateTime.of(2026, 5, 8, 10, 30, 0))
        }));
        when(entityManager.createNativeQuery(anyString())).thenReturn(query);

        var response = service.getDeviceRiskRanking(1L, 10, false);

        assertThat(response).hasSize(1);
        assertThat(response.getFirst().rank()).isEqualTo(1);
        assertThat(response.getFirst().highestLevel()).isEqualTo("CRITICAL");
        assertThat(response.getFirst().lastAlarmTime()).isEqualTo("2026-05-08 10:30:00");
    }

    private Query queryReturning(Object result) {
        Query query = mock(Query.class);
        when(query.setParameter(anyString(), any())).thenReturn(query);
        if (result instanceof List<?>) {
            when(query.getResultList()).thenReturn((List) result);
        } else {
            when(query.getSingleResult()).thenReturn(result);
        }
        return query;
    }
}
