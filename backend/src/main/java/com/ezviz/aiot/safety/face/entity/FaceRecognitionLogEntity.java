package com.ezviz.aiot.safety.face.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "face_recognition_log")
public class FaceRecognitionLogEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "project_id", nullable = false)
    private Long projectId;

    @Column(name = "device_serial", length = 64)
    private String deviceSerial;

    @Column(name = "channel_no")
    private Integer channelNo = 1;

    @Column(name = "capture_url", length = 512)
    private String captureUrl;

    @Column(name = "recognized_name", length = 80)
    private String recognizedName;

    @Column(name = "face_id", length = 64)
    private String faceId;

    @Column(name = "similarity", precision = 5, scale = 4)
    private BigDecimal similarity;

    @Column(name = "raw_response_json", columnDefinition = "TEXT")
    private String rawResponseJson;

    @Column(name = "admin_judgment", length = 16)
    private String adminJudgment = "PENDING";

    @Column(name = "judged_by")
    private Long judgedBy;

    @Column(name = "error_note", length = 255)
    private String errorNote;

    @Column(name = "judged_at")
    private LocalDateTime judgedAt;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }
    public String getDeviceSerial() { return deviceSerial; }
    public void setDeviceSerial(String deviceSerial) { this.deviceSerial = deviceSerial; }
    public Integer getChannelNo() { return channelNo; }
    public void setChannelNo(Integer channelNo) { this.channelNo = channelNo; }
    public String getCaptureUrl() { return captureUrl; }
    public void setCaptureUrl(String captureUrl) { this.captureUrl = captureUrl; }
    public String getRecognizedName() { return recognizedName; }
    public void setRecognizedName(String recognizedName) { this.recognizedName = recognizedName; }
    public String getFaceId() { return faceId; }
    public void setFaceId(String faceId) { this.faceId = faceId; }
    public BigDecimal getSimilarity() { return similarity; }
    public void setSimilarity(BigDecimal similarity) { this.similarity = similarity; }
    public String getRawResponseJson() { return rawResponseJson; }
    public void setRawResponseJson(String rawResponseJson) { this.rawResponseJson = rawResponseJson; }
    public String getAdminJudgment() { return adminJudgment; }
    public void setAdminJudgment(String adminJudgment) { this.adminJudgment = adminJudgment; }
    public String getErrorNote() { return errorNote; }
    public void setErrorNote(String errorNote) { this.errorNote = errorNote; }
    public Long getJudgedBy() { return judgedBy; }
    public void setJudgedBy(Long judgedBy) { this.judgedBy = judgedBy; }
    public LocalDateTime getJudgedAt() { return judgedAt; }
    public void setJudgedAt(LocalDateTime judgedAt) { this.judgedAt = judgedAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
