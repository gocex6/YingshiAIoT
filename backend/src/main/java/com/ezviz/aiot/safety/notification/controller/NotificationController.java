package com.ezviz.aiot.safety.notification.controller;

import com.ezviz.aiot.safety.common.dto.StatusUpdateRequest;
import com.ezviz.aiot.safety.notification.dto.MessageTemplateRequest;
import com.ezviz.aiot.safety.notification.dto.MessageTemplateResponse;
import com.ezviz.aiot.safety.notification.dto.NotificationRequest;
import com.ezviz.aiot.safety.notification.dto.NotificationResponse;
import com.ezviz.aiot.safety.notification.dto.UnreadCountResponse;
import com.ezviz.aiot.safety.notification.service.NotificationService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class NotificationController {
    private final NotificationService service;

    public NotificationController(NotificationService service) {
        this.service = service;
    }

    @GetMapping("/notifications")
    public List<NotificationResponse> listNotifications(@RequestParam(required = false) Long projectId) {
        return service.listNotifications(projectId);
    }

    @GetMapping("/notifications/{id}")
    public NotificationResponse getNotification(@PathVariable Long id) { return service.getNotification(id); }

    @PostMapping("/notifications")
    public NotificationResponse createNotification(@Valid @RequestBody NotificationRequest request) { return service.createNotification(request); }

    @PostMapping("/notifications/{id}/read")
    public NotificationResponse markRead(@PathVariable Long id) { return service.markRead(id); }

    @PostMapping("/notifications/{id}/retry")
    public NotificationResponse retry(@PathVariable Long id) { return service.retry(id); }

    @GetMapping("/notifications/unread-count")
    public UnreadCountResponse unreadCount() { return service.unreadCount(); }

    @GetMapping("/message-templates")
    public List<MessageTemplateResponse> listTemplates() { return service.listTemplates(); }

    @PostMapping("/message-templates")
    public MessageTemplateResponse createTemplate(@Valid @RequestBody MessageTemplateRequest request) { return service.createTemplate(request); }

    @PutMapping("/message-templates/{id}")
    public MessageTemplateResponse updateTemplate(@PathVariable Long id, @Valid @RequestBody MessageTemplateRequest request) { return service.updateTemplate(id, request); }

    @PatchMapping("/message-templates/{id}/status")
    public void updateTemplateStatus(@PathVariable Long id, @Valid @RequestBody StatusUpdateRequest request) { service.updateTemplateStatus(id, request.status()); }
}
