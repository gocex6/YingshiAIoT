package com.ezviz.aiot.safety.dashboard.service;

import com.ezviz.aiot.safety.common.BusinessException;
import com.ezviz.aiot.safety.dashboard.dto.AlarmTrendResponse;
import com.ezviz.aiot.safety.dashboard.dto.AlarmTypeDistributionResponse;
import com.ezviz.aiot.safety.dashboard.dto.DeviceRiskRankingResponse;
import com.ezviz.aiot.safety.dashboard.dto.SafetySummaryResponse;
import com.ezviz.aiot.safety.security.CurrentUser;
import jakarta.persistence.EntityManager;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class DashboardService {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final EntityManager entityManager;
    private final boolean mockEnabled;
    private final CurrentUser currentUser;

    public DashboardService(EntityManager entityManager, @Value("${DASHBOARD_MOCK_ENABLED:false}") boolean mockEnabled, CurrentUser currentUser) {
        this.entityManager = entityManager;
        this.mockEnabled = mockEnabled;
        this.currentUser = currentUser;
    }

    private Long resolveProjectId(Long projectId) {
        Long resolved = projectId != null ? projectId : currentUser.projectIdOrNull();
        if (resolved == null) throw new BusinessException("MISSING_PROJECT_ID", "无法确定项目ID", HttpStatus.BAD_REQUEST);
        return resolved;
    }

    @Transactional(readOnly = true)
    public SafetySummaryResponse getSummary(Long projectId, boolean mock) {
        if (useMock(mock)) {
            return new SafetySummaryResponse(12, 46, 3, 38, 96.8, 145, 150);
        }
        Long normalizedProjectId = resolveProjectId(projectId);
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        LocalDateTime startOfTomorrow = startOfDay.plusDays(1);
        long pending = count("""
                SELECT COUNT(1) FROM alarm
                WHERE deleted_at IS NULL
                  AND project_id = :projectId
                  AND alarm_status IN ('PENDING_CONFIRM', 'PROCESSING', 'PENDING_REVIEW')
                """, normalizedProjectId);
        long processed = count("""
                SELECT COUNT(1) FROM alarm
                WHERE deleted_at IS NULL
                  AND project_id = :projectId
                  AND alarm_status IN ('CLOSED', 'FALSE_POSITIVE')
                """, normalizedProjectId);
        long overdue = count("""
                SELECT COUNT(1)
                FROM disposal_task dt
                JOIN alarm a ON a.id = dt.alarm_id AND a.deleted_at IS NULL
                WHERE dt.deleted_at IS NULL
                  AND dt.project_id = :projectId
                  AND dt.task_status NOT IN ('CLOSED', 'FALSE_POSITIVE')
                  AND dt.due_at < CURRENT_TIMESTAMP
                """, normalizedProjectId);
        long today = ((Number) entityManager.createNativeQuery("""
                SELECT COUNT(1) FROM alarm
                WHERE deleted_at IS NULL
                  AND project_id = :projectId
                  AND occurred_at >= :startOfDay
                  AND occurred_at < :startOfTomorrow
                """)
                .setParameter("projectId", normalizedProjectId)
                .setParameter("startOfDay", startOfDay)
                .setParameter("startOfTomorrow", startOfTomorrow)
                .getSingleResult()).longValue();
        long totalDevices = count("""
                SELECT COUNT(1) FROM ezviz_device
                WHERE deleted_at IS NULL AND project_id = :projectId
                """, normalizedProjectId);
        long onlineDevices = count("""
                SELECT COUNT(1) FROM ezviz_device
                WHERE deleted_at IS NULL AND project_id = :projectId AND online_status = 'ONLINE'
                """, normalizedProjectId);
        double onlineRate = totalDevices == 0 ? 0 : Math.round((onlineDevices * 10000.0 / totalDevices)) / 100.0;
        return new SafetySummaryResponse(pending, processed, overdue, today, onlineRate, onlineDevices, totalDevices);
    }

    @Transactional(readOnly = true)
    public List<AlarmTrendResponse> getAlarmTrend(Long projectId, int days, boolean mock) {
        int safeDays = Math.min(Math.max(days, 1), 31);
        if (useMock(mock)) {
            LocalDate start = LocalDate.now().minusDays(safeDays - 1L);
            long[] alarms = {18, 24, 16, 31, 22, 28, 38};
            long[] critical = {2, 3, 1, 4, 2, 3, 5};
            long[] processed = {14, 18, 15, 25, 20, 24, 30};
            List<AlarmTrendResponse> data = new ArrayList<>();
            for (int i = 0; i < safeDays; i++) {
                int index = i % alarms.length;
                data.add(new AlarmTrendResponse(start.plusDays(i).toString(), alarms[index], critical[index], processed[index]));
            }
            return data;
        }
        Long normalizedProjectId = resolveProjectId(projectId);
        LocalDate startDate = LocalDate.now().minusDays(safeDays - 1L);
        LocalDateTime startTime = startDate.atStartOfDay();
        LocalDateTime endTime = LocalDate.now().plusDays(1).atStartOfDay();
        @SuppressWarnings("unchecked")
        List<Object[]> rows = entityManager.createNativeQuery("""
                SELECT DATE(occurred_at) AS alarm_date,
                       COUNT(1) AS alarm_count,
                       SUM(CASE WHEN alarm_level = 'CRITICAL' THEN 1 ELSE 0 END) AS critical_count,
                       SUM(CASE WHEN alarm_status IN ('CLOSED', 'FALSE_POSITIVE') THEN 1 ELSE 0 END) AS processed_count
                FROM alarm
                WHERE deleted_at IS NULL
                  AND project_id = :projectId
                  AND occurred_at >= :startTime
                  AND occurred_at < :endTime
                GROUP BY DATE(occurred_at)
                ORDER BY alarm_date
                """)
                .setParameter("projectId", normalizedProjectId)
                .setParameter("startTime", startTime)
                .setParameter("endTime", endTime)
                .getResultList();
        Map<String, AlarmTrendResponse> byDate = new LinkedHashMap<>();
        for (Object[] row : rows) {
            String date = toLocalDate(row[0]).toString();
            byDate.put(date, new AlarmTrendResponse(date, number(row[1]), number(row[2]), number(row[3])));
        }
        List<AlarmTrendResponse> result = new ArrayList<>();
        for (int i = 0; i < safeDays; i++) {
            String date = startDate.plusDays(i).toString();
            result.add(byDate.getOrDefault(date, new AlarmTrendResponse(date, 0, 0, 0)));
        }
        return result;
    }

    @Transactional(readOnly = true)
    public List<AlarmTypeDistributionResponse> getAlarmTypeDistribution(Long projectId, boolean mock) {
        if (useMock(mock)) {
            return List.of(
                    new AlarmTypeDistributionResponse("HELMET", typeName("HELMET"), 42, 42.0),
                    new AlarmTypeDistributionResponse("REFLECTIVE_VEST", typeName("REFLECTIVE_VEST"), 28, 28.0),
                    new AlarmTypeDistributionResponse("AREA_INTRUSION", typeName("AREA_INTRUSION"), 18, 18.0),
                    new AlarmTypeDistributionResponse("SMOKE_FIRE", typeName("SMOKE_FIRE"), 12, 12.0)
            );
        }
        Long normalizedProjectId = resolveProjectId(projectId);
        @SuppressWarnings("unchecked")
        List<Object[]> rows = entityManager.createNativeQuery("""
                SELECT alarm_type, COUNT(1)
                FROM alarm
                WHERE deleted_at IS NULL
                  AND project_id = :projectId
                GROUP BY alarm_type
                ORDER BY COUNT(1) DESC
                """)
                .setParameter("projectId", normalizedProjectId)
                .getResultList();
        long total = rows.stream().mapToLong(row -> number(row[1])).sum();
        return rows.stream()
                .map(row -> {
                    String type = String.valueOf(row[0]);
                    long count = number(row[1]);
                    double ratio = total == 0 ? 0 : Math.round(count * 10000.0 / total) / 100.0;
                    return new AlarmTypeDistributionResponse(type, typeName(type), count, ratio);
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public List<DeviceRiskRankingResponse> getDeviceRiskRanking(Long projectId, int limit, boolean mock) {
        int safeLimit = Math.min(Math.max(limit, 1), 50);
        if (useMock(mock)) {
            return List.of(
                    new DeviceRiskRankingResponse(1, 1L, "A2入口枪机", "主体施工区", 16, 4, "CRITICAL", "2026-05-08 10:30:00"),
                    new DeviceRiskRankingResponse(2, 2L, "材料区球机", "材料堆放区", 12, 3, "CRITICAL", "2026-05-08 09:42:00"),
                    new DeviceRiskRankingResponse(3, 4L, "塔吊北侧", "塔吊作业区", 9, 2, "IMPORTANT", "2026-05-07 18:20:00"),
                    new DeviceRiskRankingResponse(4, 3L, "配电房枪机", "配电房", 7, 1, "IMPORTANT", "2026-05-07 16:05:00")
            ).stream().limit(safeLimit).toList();
        }
        Long normalizedProjectId = resolveProjectId(projectId);
        @SuppressWarnings("unchecked")
        List<Object[]> rows = entityManager.createNativeQuery("""
                SELECT d.id,
                       d.device_name,
                       ca.area_name,
                       COUNT(a.id) AS alarm_count,
                       SUM(CASE WHEN a.alarm_status IN ('PENDING_CONFIRM', 'PROCESSING', 'PENDING_REVIEW') THEN 1 ELSE 0 END) AS pending_count,
                       MIN(CASE a.alarm_level WHEN 'CRITICAL' THEN 1 WHEN 'IMPORTANT' THEN 2 ELSE 3 END) AS highest_level_rank,
                       MAX(a.occurred_at) AS last_alarm_time
                FROM alarm a
                JOIN ezviz_device d ON d.id = a.device_id AND d.deleted_at IS NULL
                JOIN construction_area ca ON ca.id = a.area_id
                WHERE a.deleted_at IS NULL
                  AND a.project_id = :projectId
                GROUP BY d.id, d.device_name, ca.area_name
                ORDER BY alarm_count DESC, pending_count DESC, last_alarm_time DESC
                LIMIT :limit
                """)
                .setParameter("projectId", normalizedProjectId)
                .setParameter("limit", safeLimit)
                .getResultList();
        List<DeviceRiskRankingResponse> result = new ArrayList<>();
        for (int i = 0; i < rows.size(); i++) {
            Object[] row = rows.get(i);
            result.add(new DeviceRiskRankingResponse(
                    i + 1,
                    number(row[0]),
                    String.valueOf(row[1]),
                    String.valueOf(row[2]),
                    number(row[3]),
                    number(row[4]),
                    levelName(number(row[5])),
                    toDateTime(row[6])
            ));
        }
        return result;
    }

    private boolean useMock(boolean mock) {
        return mock || mockEnabled;
    }

    private long count(String sql, Long projectId) {
        return ((Number) entityManager.createNativeQuery(sql)
                .setParameter("projectId", projectId)
                .getSingleResult()).longValue();
    }

    private long number(Object value) {
        return value == null ? 0L : ((Number) value).longValue();
    }

    private LocalDate toLocalDate(Object value) {
        if (value instanceof Date date) {
            return date.toLocalDate();
        }
        if (value instanceof java.util.Date date) {
            return new Date(date.getTime()).toLocalDate();
        }
        return LocalDate.parse(String.valueOf(value));
    }

    private String toDateTime(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Timestamp timestamp) {
            return timestamp.toLocalDateTime().format(DATE_TIME_FORMATTER);
        }
        if (value instanceof LocalDateTime dateTime) {
            return dateTime.format(DATE_TIME_FORMATTER);
        }
        return String.valueOf(value);
    }

    private String typeName(String type) {
        return switch (String.valueOf(type).toUpperCase(Locale.ROOT)) {
            case "HELMET" -> "安全帽识别";
            case "REFLECTIVE_VEST" -> "反光衣识别";
            case "SMOKE_FIRE" -> "烟火识别";
            case "AREA_INTRUSION" -> "区域入侵";
            case "PERSON" -> "人员识别";
            default -> "其他告警";
        };
    }

    private String levelName(long rank) {
        if (rank == 1) {
            return "CRITICAL";
        }
        if (rank == 2) {
            return "IMPORTANT";
        }
        return "NORMAL";
    }
}
