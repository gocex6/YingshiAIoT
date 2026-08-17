package com.ezviz.aiot.safety.alarm.service;

import com.ezviz.aiot.safety.alarm.dto.AlarmDetailResponse;
import com.ezviz.aiot.safety.alarm.dto.CloseAlarmRequest;
import com.ezviz.aiot.safety.alarm.dto.ConfirmAlarmRequest;
import com.ezviz.aiot.safety.alarm.dto.DispatchAlarmRequest;
import com.ezviz.aiot.safety.alarm.dto.RectifyAlarmRequest;
import com.ezviz.aiot.safety.alarm.entity.AlarmEntity;
import com.ezviz.aiot.safety.alarm.entity.DisposalLogEntity;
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
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class AlarmHandleService {

    private static final String PENDING_CONFIRM = "PENDING_CONFIRM";
    private static final String PROCESSING = "PROCESSING";
    private static final String PENDING_REVIEW = "PENDING_REVIEW";
    private static final String CLOSED = "CLOSED";
    private static final String FALSE_POSITIVE = "FALSE_POSITIVE";

    private final AlarmEntityRepository alarmRepository;
    private final DisposalTaskRepository taskRepository;
    private final DisposalLogRepository logRepository;
    private final HandleRecordRepository handleRecordRepository;
    private final AuditTrailService auditTrailService;
    private final AlarmQueryService alarmQueryService;
    private final ObjectMapper objectMapper;
    private final CurrentUser currentUser;
    private final NotificationService notificationService;

    public AlarmHandleService(
            AlarmEntityRepository alarmRepository,
            DisposalTaskRepository taskRepository,
            DisposalLogRepository logRepository,
            HandleRecordRepository handleRecordRepository,
            AuditTrailService auditTrailService,
            AlarmQueryService alarmQueryService,
            ObjectMapper objectMapper,
            CurrentUser currentUser,
            NotificationService notificationService
    ) {
        this.alarmRepository = alarmRepository;
        this.taskRepository = taskRepository;
        this.logRepository = logRepository;
        this.handleRecordRepository = handleRecordRepository;
        this.auditTrailService = auditTrailService;
        this.alarmQueryService = alarmQueryService;
        this.objectMapper = objectMapper;
        this.currentUser = currentUser;
        this.notificationService = notificationService;
    }

    @Transactional
    public AlarmDetailResponse confirm(Long alarmId, ConfirmAlarmRequest request) {
        AlarmEntity alarm = getAlarm(alarmId);
        ensureStatus(alarm, List.of(PENDING_CONFIRM), "Only pending alarms can be confirmed");
        DisposalTaskEntity task = getOrCreateTask(alarm);
        applyTransition(alarm, task, "CONFIRMED", PROCESSING, request.operatorUserId(), request.note(), null);
        return alarmQueryService.getAlarmDetail(alarmId);
    }

    @Transactional
    public AlarmDetailResponse dispatch(Long alarmId, DispatchAlarmRequest request) {
        AlarmEntity alarm = getAlarm(alarmId);
        ensureStatus(alarm, List.of(PENDING_CONFIRM, PROCESSING), "Only pending or processing alarms can be dispatched");
        DisposalTaskEntity task = getOrCreateTask(alarm);
        task.setAssignedTeamId(request.assignedTeamId());
        task.setAssigneeUserId(request.assigneeUserId());
        applyTransition(alarm, task, "DISPATCHED", PROCESSING, request.operatorUserId(), request.note(), null);
        return alarmQueryService.getAlarmDetail(alarmId);
    }

    @Transactional
    public AlarmDetailResponse rectify(Long alarmId, RectifyAlarmRequest request) {
        AlarmEntity alarm = getAlarm(alarmId);
        ensureStatus(alarm, List.of(PROCESSING), "Only processing alarms can be rectified");
        DisposalTaskEntity task = getOrCreateTask(alarm);
        String attachments = writeJson(request.attachments() == null ? List.of() : request.attachments());
        applyTransition(alarm, task, "FEEDBACK", PENDING_REVIEW, request.operatorUserId(), request.note(), attachments);
        return alarmQueryService.getAlarmDetail(alarmId);
    }

    @Transactional
    public AlarmDetailResponse close(Long alarmId, CloseAlarmRequest request) {
        AlarmEntity alarm = getAlarm(alarmId);
        String result = request.result() == null || request.result().isBlank() ? CLOSED : request.result();
        if (!CLOSED.equals(result) && !FALSE_POSITIVE.equals(result)) {
            throw new BusinessException("INVALID_CLOSE_RESULT", "Close result must be CLOSED or FALSE_POSITIVE", HttpStatus.BAD_REQUEST);
        }
        if (FALSE_POSITIVE.equals(result)) {
            ensureStatus(alarm, List.of(PENDING_CONFIRM, PROCESSING, PENDING_REVIEW), "Closed alarms cannot be marked as false positive");
        } else {
            ensureStatus(alarm, List.of(PROCESSING, PENDING_REVIEW), "Only processing or pending review alarms can be closed");
        }
        DisposalTaskEntity task = getOrCreateTask(alarm);
        applyTransition(alarm, task, result, result, request.operatorUserId(), request.note(), null);
        return alarmQueryService.getAlarmDetail(alarmId);
    }

    private AlarmEntity getAlarm(Long alarmId) {
        return alarmRepository.findByIdAndDeletedAtIsNull(alarmId)
                .orElseThrow(() -> new BusinessException("ALARM_NOT_FOUND", "Alarm not found", HttpStatus.NOT_FOUND));
    }

    private DisposalTaskEntity getOrCreateTask(AlarmEntity alarm) {
        return taskRepository.findFirstByAlarmIdAndDeletedAtIsNullOrderByIdDesc(alarm.getId())
                .orElseGet(() -> {
                    DisposalTaskEntity task = new DisposalTaskEntity();
                    task.setProjectId(alarm.getProjectId());
                    task.setAlarmId(alarm.getId());
                    task.setTaskNo("TASK-" + System.nanoTime());
                    task.setTaskTitle(alarm.getAlarmTitle());
                    task.setTaskStatus(alarm.getAlarmStatus());
                    task.setDueAt(LocalDateTime.now().plusHours(2));
                    return taskRepository.save(task);
                });
    }

    private void ensureStatus(AlarmEntity alarm, List<String> allowed, String message) {
        if (!allowed.contains(alarm.getAlarmStatus())) {
            throw new BusinessException("INVALID_ALARM_TRANSITION", message, HttpStatus.CONFLICT);
        }
    }

    private void applyTransition(
            AlarmEntity alarm,
            DisposalTaskEntity task,
            String action,
            String toStatus,
            Long operatorUserId,
            String note,
            String attachmentJson
    ) {
        String fromStatus = alarm.getAlarmStatus();
        Long resolvedOperatorUserId = operatorUserId == null ? currentUser.userIdOrNull() : operatorUserId;
        LocalDateTime now = LocalDateTime.now();
        alarm.setAlarmStatus(toStatus);
        task.setTaskStatus(toStatus);
        if (CLOSED.equals(toStatus) || FALSE_POSITIVE.equals(toStatus)) {
            task.setFinishedAt(now);
        }
        alarmRepository.save(alarm);
        taskRepository.save(task);

        HandleRecordEntity record = new HandleRecordEntity();
        record.setAlarmId(alarm.getId());
        record.setTaskId(task.getId());
        record.setActionType(action);
        record.setFromStatus(fromStatus);
        record.setToStatus(toStatus);
        record.setOperatorUserId(resolvedOperatorUserId);
        record.setHandleNote(note);
        record.setAttachmentJson(attachmentJson);
        record.setHandledAt(now);
        handleRecordRepository.save(record);

        DisposalLogEntity log = new DisposalLogEntity();
        log.setAlarmId(alarm.getId());
        log.setTaskId(task.getId());
        log.setOperatorUserId(resolvedOperatorUserId);
        log.setActionType(action);
        log.setActionNote(note);
        log.setAttachmentJson(attachmentJson);
        log.setOperatedAt(now);
        logRepository.save(log);

        auditTrailService.record(
                alarm.getProjectId(),
                resolvedOperatorUserId,
                "ALARM_WORKFLOW",
                action,
                "Alarm " + alarm.getAlarmNo() + " status " + fromStatus + " -> " + toStatus,
                writeJson(Map.of("alarmId", alarm.getId(), "fromStatus", fromStatus, "toStatus", toStatus, "note", note == null ? "" : note)),
                "SUCCESS"
        );

        if ("DISPATCHED".equals(action) && task.getAssigneeUserId() != null) {
            notificationService.notifyDispatch(alarm.getProjectId(), alarm.getId(), task.getAssigneeUserId(), "处置任务派发：" + alarm.getAlarmNo(), alarm.getAlarmTitle());
        }
    }

    private String writeJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException exception) {
            throw new BusinessException("INVALID_JSON_PAYLOAD", "Payload cannot be serialized", HttpStatus.BAD_REQUEST);
        }
    }
}
