package com.ezviz.aiot.safety.face.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "face_collection")
public class FaceCollectionEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "collection_id", nullable = false, length = 64, unique = true)
    private String collectionId;

    @Column(name = "collection_name", nullable = false, length = 128)
    private String collectionName;

    @Column(name = "collection_desc", length = 256)
    private String collectionDesc;

    @Column(name = "project_id", nullable = false)
    private Long projectId;

    @Column(name = "status", nullable = false, length = 24)
    private String status = "ACTIVE";

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    public Long getId() { return id; }
    public String getCollectionId() { return collectionId; }
    public String getCollectionName() { return collectionName; }
    public String getCollectionDesc() { return collectionDesc; }
    public Long getProjectId() { return projectId; }
    public String getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getDeletedAt() { return deletedAt; }

    public void setCollectionId(String collectionId) { this.collectionId = collectionId; }
    public void setCollectionName(String collectionName) { this.collectionName = collectionName; }
    public void setCollectionDesc(String collectionDesc) { this.collectionDesc = collectionDesc; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }
    public void setStatus(String status) { this.status = status; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setDeletedAt(LocalDateTime deletedAt) { this.deletedAt = deletedAt; }
}
