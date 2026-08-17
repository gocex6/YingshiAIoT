package com.ezviz.aiot.safety.dashboard.controller;

import com.ezviz.aiot.safety.dashboard.dto.AlarmTrendResponse;
import com.ezviz.aiot.safety.dashboard.dto.AlarmTypeDistributionResponse;
import com.ezviz.aiot.safety.dashboard.dto.DeviceRiskRankingResponse;
import com.ezviz.aiot.safety.dashboard.dto.SafetySummaryResponse;
import com.ezviz.aiot.safety.dashboard.service.DashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/summary")
    public SafetySummaryResponse getSummary(
            @RequestParam(required = false) Long projectId,
            @RequestParam(defaultValue = "false") boolean mock
    ) {
        return dashboardService.getSummary(projectId, mock);
    }

    @GetMapping("/alarm-trend")
    public List<AlarmTrendResponse> getAlarmTrend(
            @RequestParam(required = false) Long projectId,
            @RequestParam(defaultValue = "7") int days,
            @RequestParam(defaultValue = "false") boolean mock
    ) {
        return dashboardService.getAlarmTrend(projectId, days, mock);
    }

    @GetMapping("/alarm-type-distribution")
    public List<AlarmTypeDistributionResponse> getAlarmTypeDistribution(
            @RequestParam(required = false) Long projectId,
            @RequestParam(defaultValue = "false") boolean mock
    ) {
        return dashboardService.getAlarmTypeDistribution(projectId, mock);
    }

    @GetMapping("/device-risk-ranking")
    public List<DeviceRiskRankingResponse> getDeviceRiskRanking(
            @RequestParam(required = false) Long projectId,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(defaultValue = "false") boolean mock
    ) {
        return dashboardService.getDeviceRiskRanking(projectId, limit, mock);
    }
}
