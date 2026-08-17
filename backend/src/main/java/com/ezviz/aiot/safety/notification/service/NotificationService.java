package com.ezviz.aiot.safety.notification.service;

import com.ezviz.aiot.safety.audit.service.AuditTrailService;
import com.ezviz.aiot.safety.auth.entity.SysUserEntity;
import com.ezviz.aiot.safety.auth.repository.SysUserRepository;
import com.ezviz.aiot.safety.common.BusinessException;
import com.ezviz.aiot.safety.notification.dto.MessageTemplateRequest;
import com.ezviz.aiot.safety.notification.dto.MessageTemplateResponse;
import com.ezviz.aiot.safety.notification.dto.NotificationRequest;
import com.ezviz.aiot.safety.notification.dto.NotificationResponse;
import com.ezviz.aiot.safety.notification.dto.UnreadCountResponse;
import com.ezviz.aiot.safety.notification.entity.MessageTemplateEntity;
import com.ezviz.aiot.safety.notification.entity.NotificationMessageEntity;
import com.ezviz.aiot.safety.notification.repository.MessageTemplateRepository;
import com.ezviz.aiot.safety.notification.repository.NotificationMessageRepository;
import com.ezviz.aiot.safety.security.CurrentUser;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationService {
    private final NotificationMessageRepository notificationRepository;
    private final MessageTemplateRepository templateRepository;
    private final SysUserRepository userRepository;
    private final CurrentUser currentUser;
    private final AuditTrailService auditTrailService;

    public NotificationService(NotificationMessageRepository notificationRepository,
                               MessageTemplateRepository templateRepository,
                               SysUserRepository userRepository,
                               CurrentUser currentUser,
                               AuditTrailService auditTrailService) {
        this.notificationRepository = notificationRepository;
        this.templateRepository = templateRepository;
        this.userRepository = userRepository;
        this.currentUser = currentUser;
        this.auditTrailService = auditTrailService;
    }

    public List<NotificationResponse> listNotifications(Long projectId) {
        Long userId = currentUser.userIdOrNull();
        return notificationRepository.findByReceiverUserIdAndDeletedAtIsNullOrderByIdDesc(userId).stream().map(this::toResponse).toList();
    }

    public NotificationResponse getNotification(Long id) {
        NotificationMessageEntity entity = getOwnedNotification(id);
        return toResponse(entity);
    }

    @Transactional
    public NotificationResponse createNotification(NotificationRequest request) {
        NotificationMessageEntity entity = new NotificationMessageEntity();
        entity.setProjectId(request.projectId());
        entity.setAlarmId(request.alarmId());
        entity.setReceiverUserId(request.receiverUserId());
        entity.setChannel(request.channel());
        entity.setTitle(request.title());
        entity.setContent(request.content());
        send(entity, false);
        NotificationMessageEntity saved = notificationRepository.save(entity);
        auditTrailService.record(request.projectId(), currentUser.userIdOrNull(), "NOTIFICATION", "CREATE", "Create notification " + request.channel(), request.title(), "SUCCESS");
        return toResponse(saved);
    }

    @Transactional
    public NotificationResponse markRead(Long id) {
        NotificationMessageEntity entity = getOwnedNotification(id);
        entity.setReadAt(LocalDateTime.now());
        notificationRepository.save(entity);
        return toResponse(entity);
    }

    @Transactional
    public NotificationResponse retry(Long id) {
        NotificationMessageEntity entity = getOwnedNotification(id);
        send(entity, true);
        notificationRepository.save(entity);
        auditTrailService.record(entity.getProjectId(), currentUser.userIdOrNull(), "NOTIFICATION", "RETRY", "Retry notification " + entity.getId(), entity.getTitle(), "SUCCESS");
        return toResponse(entity);
    }

    public UnreadCountResponse unreadCount() {
        return new UnreadCountResponse(notificationRepository.countByReceiverUserIdAndReadAtIsNullAndDeletedAtIsNull(currentUser.userIdOrNull()));
    }

    public List<MessageTemplateResponse> listTemplates() {
        return templateRepository.findByDeletedAtIsNullOrderByIdAsc().stream().map(this::toResponse).toList();
    }

    @Transactional
    public MessageTemplateResponse createTemplate(MessageTemplateRequest request) {
        templateRepository.findByTemplateCodeAndDeletedAtIsNull(request.templateCode()).ifPresent(item -> {
            throw new BusinessException("TEMPLATE_CODE_EXISTS", "Template code already exists", HttpStatus.BAD_REQUEST);
        });
        MessageTemplateEntity entity = new MessageTemplateEntity();
        apply(entity, request);
        MessageTemplateEntity saved = templateRepository.save(entity);
        auditTrailService.record(1L, currentUser.userIdOrNull(), "MESSAGE_TEMPLATE", "CREATE", "Create template " + request.templateCode(), request.templateCode(), "SUCCESS");
        return toResponse(saved);
    }

    @Transactional
    public MessageTemplateResponse updateTemplate(Long id, MessageTemplateRequest request) {
        MessageTemplateEntity entity = templateRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new BusinessException("TEMPLATE_NOT_FOUND", "Template not found", HttpStatus.NOT_FOUND));
        apply(entity, request);
        templateRepository.save(entity);
        auditTrailService.record(1L, currentUser.userIdOrNull(), "MESSAGE_TEMPLATE", "UPDATE", "Update template " + entity.getTemplateCode(), entity.getTemplateCode(), "SUCCESS");
        return toResponse(entity);
    }

    @Transactional
    public void updateTemplateStatus(Long id, String status) {
        MessageTemplateEntity entity = templateRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new BusinessException("TEMPLATE_NOT_FOUND", "Template not found", HttpStatus.NOT_FOUND));
        entity.setStatus(status);
        templateRepository.save(entity);
        auditTrailService.record(1L, currentUser.userIdOrNull(), "MESSAGE_TEMPLATE", "UPDATE_STATUS", "Update template status " + entity.getTemplateCode(), status, "SUCCESS");
    }

    @Transactional
    public void notifyAlarmCreated(Long projectId, Long alarmId, String title, String content) {
        userRepository.findEnabledUserIdsByRoleCode("SAFETY_OFFICER")
                .forEach(userId -> {
                    NotificationMessageEntity entity = new NotificationMessageEntity();
                    entity.setProjectId(projectId);
                    entity.setAlarmId(alarmId);
                    entity.setReceiverUserId(userId);
                    entity.setChannel("WEB");
                    entity.setTitle(title);
                    entity.setContent(content);
                    send(entity, false);
                    notificationRepository.save(entity);
                });
    }

    @Transactional
    public void notifyDispatch(Long projectId, Long alarmId, Long receiverUserId, String title, String content) {
        if (receiverUserId == null) {
            return;
        }
        NotificationMessageEntity entity = new NotificationMessageEntity();
        entity.setProjectId(projectId);
        entity.setAlarmId(alarmId);
        entity.setReceiverUserId(receiverUserId);
        entity.setChannel("WEB");
        entity.setTitle(title);
        entity.setContent(content);
        send(entity, false);
        notificationRepository.save(entity);
    }

    private NotificationMessageEntity getOwnedNotification(Long id) {
        NotificationMessageEntity entity = notificationRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new BusinessException("NOTIFICATION_NOT_FOUND", "Notification not found", HttpStatus.NOT_FOUND));
        Long current = currentUser.userIdOrNull();
        if (current == null || (!current.equals(entity.getReceiverUserId()) && currentUser.get().map(user -> user.permissions().contains("system:manage")).orElse(false) == false)) {
            throw new BusinessException("NOTIFICATION_FORBIDDEN", "Notification is not accessible", HttpStatus.FORBIDDEN);
        }
        return entity;
    }

    private void send(NotificationMessageEntity entity, boolean retry) {
        LocalDateTime now = LocalDateTime.now();
        if ("WEB".equals(entity.getChannel())) {
            entity.setSendStatus("SENT");
            entity.setFailureReason(null);
            entity.setSentAt(now);
            return;
        }
        entity.setSendStatus("FAILED");
        entity.setFailureReason(retry ? "Provider stub retry failed: provider not configured" : "Provider stub failed: provider not configured");
        entity.setSentAt(now);
    }

    private NotificationResponse toResponse(NotificationMessageEntity entity) {
        return new NotificationResponse(entity.getId(), entity.getProjectId(), entity.getAlarmId(), entity.getReceiverUserId(), userRepository.findByIdAndDeletedAtIsNull(entity.getReceiverUserId()).map(SysUserEntity::getDisplayName).orElse(null), entity.getChannel(), entity.getTitle(), entity.getContent(), entity.getSendStatus(), entity.getFailureReason(), entity.getSentAt(), entity.getReadAt());
    }

    private MessageTemplateResponse toResponse(MessageTemplateEntity entity) {
        return new MessageTemplateResponse(entity.getId(), entity.getTemplateCode(), entity.getTemplateName(), entity.getChannel(), entity.getTitleTemplate(), entity.getContentTemplate(), entity.getStatus());
    }

    private void apply(MessageTemplateEntity entity, MessageTemplateRequest request) {
        entity.setTemplateCode(request.templateCode());
        entity.setTemplateName(request.templateName());
        entity.setChannel(request.channel());
        entity.setTitleTemplate(request.titleTemplate());
        entity.setContentTemplate(request.contentTemplate());
        entity.setStatus(request.status());
    }
}
