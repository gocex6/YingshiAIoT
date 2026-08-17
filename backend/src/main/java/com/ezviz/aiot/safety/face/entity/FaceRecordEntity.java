package com.ezviz.aiot.safety.face.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "face_record")
public class FaceRecordEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "collection_id", nullable = false, length = 64)
    private String collectionId;

    @Column(name = "personnel_id")
    private Long personnelId;

    @Column(name = "face_id", nullable = false, length = 64)
    private String faceId;

    @Column(name = "name", length = 80)
    private String name;

    @Column(name = "image_base64", columnDefinition = "MEDIUMTEXT")
    private String imageBase64;

    @Column(name = "status", nullable = false, length = 24)
    private String status = "ACTIVE";

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    public Long getId() { return id; }
    public String getCollectionId() { return collectionId; }
    public Long getPersonnelId() { return personnelId; }
    public String getFaceId() { return faceId; }
    public String getName() { return name; }
    public String getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getDeletedAt() { return deletedAt; }

    public void setCollectionId(String collectionId) { this.collectionId = collectionId; }
    public void setPersonnelId(Long personnelId) { this.personnelId = personnelId; }
    public void setFaceId(String faceId) { this.faceId = faceId; }
    public String getImageBase64() { return imageBase64; }
    public void setName(String name) { this.name = name; }
    public void setImageBase64(String imageBase64) { this.imageBase64 = imageBase64; }
    public void setStatus(String status) { this.status = status; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setDeletedAt(LocalDateTime deletedAt) { this.deletedAt = deletedAt; }
}
