package com.ezviz.aiot.safety.notification.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "message_template")
public class MessageTemplateEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "template_code", nullable = false, length = 64)
    private String templateCode;
    @Column(name = "template_name", nullable = false, length = 120)
    private String templateName;
    @Column(name = "channel", nullable = false, length = 24)
    private String channel;
    @Column(name = "title_template", nullable = false, length = 160)
    private String titleTemplate;
    @Column(name = "content_template", nullable = false, length = 1000)
    private String contentTemplate;
    @Column(name = "status", nullable = false, length = 24)
    private String status = "ENABLED";
    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    public Long getId() { return id; }
    public String getTemplateCode() { return templateCode; }
    public String getTemplateName() { return templateName; }
    public String getChannel() { return channel; }
    public String getTitleTemplate() { return titleTemplate; }
    public String getContentTemplate() { return contentTemplate; }
    public String getStatus() { return status; }
    public LocalDateTime getDeletedAt() { return deletedAt; }
    public void setTemplateCode(String templateCode) { this.templateCode = templateCode; }
    public void setTemplateName(String templateName) { this.templateName = templateName; }
    public void setChannel(String channel) { this.channel = channel; }
    public void setTitleTemplate(String titleTemplate) { this.titleTemplate = titleTemplate; }
    public void setContentTemplate(String contentTemplate) { this.contentTemplate = contentTemplate; }
    public void setStatus(String status) { this.status = status; }
    public void setDeletedAt(LocalDateTime deletedAt) { this.deletedAt = deletedAt; }
}
