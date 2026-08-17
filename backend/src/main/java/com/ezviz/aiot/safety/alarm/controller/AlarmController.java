package com.ezviz.aiot.safety.alarm.controller;

import com.ezviz.aiot.safety.alarm.client.EzvizSignalClient;
import com.ezviz.aiot.safety.alarm.dto.AlarmDetailResponse;
import com.ezviz.aiot.safety.alarm.dto.AlarmPageResponse;
import com.ezviz.aiot.safety.alarm.dto.AlarmSyncResponse;
import com.ezviz.aiot.safety.alarm.dto.CloseAlarmRequest;
import com.ezviz.aiot.safety.alarm.dto.ConfirmAlarmRequest;
import com.ezviz.aiot.safety.alarm.dto.ConsumerCreateResponse;
import com.ezviz.aiot.safety.alarm.dto.ConsumerListResponse;
import com.ezviz.aiot.safety.alarm.dto.DispatchAlarmRequest;
import com.ezviz.aiot.safety.alarm.dto.EventPlaybackDto;
import com.ezviz.aiot.safety.alarm.dto.RectifyAlarmRequest;
import com.ezviz.aiot.safety.alarm.entity.AlarmEntity;
import com.ezviz.aiot.safety.alarm.entity.DisposalLogEntity;
import com.ezviz.aiot.safety.alarm.entity.DisposalTaskEntity;
import com.ezviz.aiot.safety.alarm.entity.SignalConsumerEntity;
import com.ezviz.aiot.safety.alarm.repository.AlarmEntityRepository;
import com.ezviz.aiot.safety.alarm.repository.DisposalLogRepository;
import com.ezviz.aiot.safety.alarm.repository.DisposalTaskRepository;
import com.ezviz.aiot.safety.alarm.repository.SignalConsumerRepository;
import com.ezviz.aiot.safety.alarm.service.AlarmHandleService;
import com.ezviz.aiot.safety.alarm.service.AlarmQueryService;
import com.ezviz.aiot.safety.alarm.service.AlarmSyncService;
import com.ezviz.aiot.safety.device.entity.DeviceEntity;
import com.ezviz.aiot.safety.device.repository.DeviceRepository;
import com.ezviz.aiot.safety.video.entity.CameraPointEntity;
import com.ezviz.aiot.safety.video.repository.CameraPointRepository;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/alarms")
public class AlarmController {

    private final AlarmQueryService queryService;
    private final AlarmSyncService syncService;
    private final AlarmHandleService handleService;
    private final EzvizSignalClient signalClient;
    private final SignalConsumerRepository consumerRepository;
    private final DeviceRepository deviceRepository;
    private final CameraPointRepository pointRepository;
    private final AlarmEntityRepository alarmRepository;
    private final DisposalTaskRepository taskRepository;
    private final DisposalLogRepository logRepository;

    public AlarmController(AlarmQueryService queryService, AlarmSyncService syncService, AlarmHandleService handleService,
                           EzvizSignalClient signalClient, SignalConsumerRepository consumerRepository,
                           DeviceRepository deviceRepository, CameraPointRepository pointRepository,
                           AlarmEntityRepository alarmRepository, DisposalTaskRepository taskRepository,
                           DisposalLogRepository logRepository) {
        this.queryService = queryService;
        this.syncService = syncService;
        this.handleService = handleService;
        this.signalClient = signalClient;
        this.consumerRepository = consumerRepository;
        this.deviceRepository = deviceRepository;
        this.pointRepository = pointRepository;
        this.alarmRepository = alarmRepository;
        this.taskRepository = taskRepository;
        this.logRepository = logRepository;
    }

    @GetMapping
    public AlarmPageResponse listAlarms(
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long deviceId,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return queryService.listAlarms(projectId, status, deviceId, startTime, endTime, page, size);
    }

    @GetMapping("/{id}")
    public AlarmDetailResponse getAlarm(@PathVariable Long id) {
        return queryService.getAlarmDetail(id);
    }

    @PostMapping("/{id}/confirm")
    public AlarmDetailResponse confirmAlarm(@PathVariable Long id, @RequestBody(required = false) ConfirmAlarmRequest request) {
        return handleService.confirm(id, request == null ? new ConfirmAlarmRequest(null, null) : request);
    }

    @PostMapping("/{id}/dispatch")
    public AlarmDetailResponse dispatchAlarm(@PathVariable Long id, @RequestBody DispatchAlarmRequest request) {
        return handleService.dispatch(id, request);
    }

    @PostMapping("/{id}/rectify")
    public AlarmDetailResponse rectifyAlarm(@PathVariable Long id, @RequestBody RectifyAlarmRequest request) {
        return handleService.rectify(id, request);
    }

    @PostMapping("/{id}/close")
    public AlarmDetailResponse closeAlarm(@PathVariable Long id, @RequestBody CloseAlarmRequest request) {
        return handleService.close(id, request);
    }

    @PostMapping("/sync")
    public AlarmSyncResponse syncAlarms(
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) LocalDateTime startTime,
            @RequestParam(required = false) LocalDateTime endTime
    ) {
        return syncService.sync(projectId, startTime, endTime);
    }

    @GetMapping("/{id}/event-playback")
    public EventPlaybackDto getEventPlayback(@PathVariable Long id) {
        var result = queryService.getEventPlayback(id);
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) result;
        return new EventPlaybackDto(
                (String) map.getOrDefault("sourceType", ""),
                (String) map.getOrDefault("url", ""),
                (String) map.getOrDefault("startTime", ""),
                (String) map.getOrDefault("endTime", ""),
                (Boolean) map.getOrDefault("cached", false),
                (String) map.get("expiresAt")
        );
    }

    @PostMapping("/consumers")
    public ConsumerCreateResponse createConsumer(@RequestBody Map<String, String> body) {
        String consumerName = body.getOrDefault("consumerName", "group1");
        String consumerId = signalClient.createConsumer(consumerName);

        SignalConsumerEntity entity = consumerRepository.findByConsumerName(consumerName)
                .orElseGet(SignalConsumerEntity::new);
        entity.setConsumerName(consumerName);
        entity.setConsumerId(consumerId);
        entity.setStatus("ACTIVE");
        entity.setLastUsedAt(LocalDateTime.now());
        consumerRepository.save(entity);

        return new ConsumerCreateResponse(consumerId, consumerName, "CREATED");
    }

    @GetMapping("/consumers")
    public ConsumerListResponse listConsumers() {
        var entities = consumerRepository.findAllByOrderByCreatedAtDesc();
        var groups = entities.stream()
                .map(e -> e.getConsumerName() + ":" + e.getConsumerId() + ":" + e.getStatus())
                .toList();
        return new ConsumerListResponse(groups.isEmpty()
                ? java.util.List.of("group1", "group2", "group3", "group4", "group5")
                : groups,
                "Consumers auto-expire after 5 minutes of inactivity per Ezviz API spec");
    }

    @DeleteMapping("/consumers/{consumerName}")
    public Map<String, String> deleteConsumer(@PathVariable String consumerName, @RequestParam String consumerId) {
        signalClient.deleteConsumer(consumerName, consumerId);
        consumerRepository.findByConsumerName(consumerName)
                .ifPresent(consumerRepository::delete);
        return Map.of("consumerName", consumerName, "status", "DELETED");
    }

    @PostMapping("/demo")
    public Map<String, Object> createDemoAlarm(@RequestParam(defaultValue = "1") Long projectId) {
        DeviceEntity device = deviceRepository.findAll().stream().findFirst()
                .orElseThrow(() -> new RuntimeException("没有可用的设备，请先同步设备"));
        CameraPointEntity point = pointRepository.findAll().stream().findFirst()
                .orElseThrow(() -> new RuntimeException("没有可用的点位"));

        String alarmNo = "ALM-" + LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
        LocalDateTime now = LocalDateTime.now();

        AlarmEntity alarm = new AlarmEntity();
        alarm.setProjectId(projectId);
        alarm.setAreaId(1L);
        alarm.setDeviceId(device.getId());
        alarm.setPointId(point.getId());
        alarm.setRuleId(1L);
        alarm.setOwnerUserId(2L);
        alarm.setAlarmNo(alarmNo);
        alarm.setAlarmType("HELMET");
        alarm.setAlarmLevel("IMPORTANT");
        alarm.setAlarmTitle("安全帽违规检测");
        alarm.setAlarmStatus("PENDING_CONFIRM");
        alarm.setOccurredAt(now);
        alarmRepository.save(alarm);

        String taskNo = "TASK-" + LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
        DisposalTaskEntity task = new DisposalTaskEntity();
        task.setProjectId(projectId);
        task.setAlarmId(alarm.getId());
        task.setAssignedTeamId(null);
        task.setAssigneeUserId(2L);
        task.setTaskNo(taskNo);
        task.setTaskTitle("安全帽违规确认与整改");
        task.setTaskStatus("PENDING_CONFIRM");
        task.setDueAt(now.plusHours(2));
        taskRepository.save(task);

        DisposalLogEntity log = new DisposalLogEntity();
        log.setTaskId(task.getId());
        log.setAlarmId(alarm.getId());
        log.setActionType("GENERATED");
        log.setActionNote("AI检测到未佩戴安全帽，自动生成告警（演示数据）");
        log.setOperatedAt(now);
        logRepository.save(log);

        return Map.of("alarmId", alarm.getId(), "alarmNo", alarmNo, "message", "演示告警已生成");
    }
}
