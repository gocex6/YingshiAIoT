package com.ezviz.aiot.safety.face.service;

import com.ezviz.aiot.safety.device.client.EzvizApiException;
import com.ezviz.aiot.safety.face.client.EzvizFaceClient;
import com.ezviz.aiot.safety.face.dto.*;
import com.ezviz.aiot.safety.face.entity.FaceCollectionEntity;
import com.ezviz.aiot.safety.face.entity.FaceRecordEntity;
import com.ezviz.aiot.safety.face.repository.FaceCollectionRepository;
import com.ezviz.aiot.safety.face.repository.FaceRecordRepository;
import com.ezviz.aiot.safety.organization.entity.PersonnelEntity;
import com.ezviz.aiot.safety.organization.repository.PersonnelRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class FaceRecognitionService {

    private static final Logger log = LoggerFactory.getLogger(FaceRecognitionService.class);

    private final EzvizFaceClient faceClient;
    private final FaceCollectionRepository collectionRepo;
    private final FaceRecordRepository faceRecordRepo;
    private final PersonnelRepository personnelRepo;

    public FaceRecognitionService(EzvizFaceClient faceClient,
                                  FaceCollectionRepository collectionRepo,
                                  FaceRecordRepository faceRecordRepo,
                                  PersonnelRepository personnelRepo) {
        this.faceClient = faceClient;
        this.collectionRepo = collectionRepo;
        this.faceRecordRepo = faceRecordRepo;
        this.personnelRepo = personnelRepo;
    }

    // ── Collection management ──

    @Transactional
    public FaceCollectionResponse ensureCollection(Long projectId) {
        var existing = collectionRepo.findByProjectIdAndDeletedAtIsNull(projectId);
        if (existing.isPresent()) {
            var c = existing.get();
            return new FaceCollectionResponse(c.getCollectionId(), c.getCollectionName(), c.getCollectionDesc());
        }
        String name = "project-" + projectId;
        FaceCollectionResponse response = faceClient.createCollection(name, "工地项目人脸库");
        FaceCollectionEntity entity = new FaceCollectionEntity();
        entity.setCollectionId(response.collectionId());
        entity.setCollectionName(name);
        entity.setCollectionDesc("工地项目人脸库");
        entity.setProjectId(projectId);
        collectionRepo.save(entity);
        log.info("Created face collection {} for project {}", response.collectionId(), projectId);
        return response;
    }

    // ── Worker face registration ──

    @Transactional
    public FaceRegistrationResponse registerWorkerFace(Long personnelId, String imageBase64) {
        PersonnelEntity personnel = personnelRepo.findById(personnelId)
                .orElseThrow(() -> new IllegalArgumentException("人员不存在: " + personnelId));

        var existing = faceRecordRepo.findByPersonnelIdAndDeletedAtIsNull(personnelId);
        if (existing.isPresent()) {
            faceClient.deleteFace(existing.get().getCollectionId(), existing.get().getFaceId());
            existing.get().setDeletedAt(LocalDateTime.now());
            faceRecordRepo.save(existing.get());
        }

        String collectionId = ensureCollection(personnel.getProjectId()).collectionId();
        FaceRegistrationRequest request = new FaceRegistrationRequest(
                collectionId, imageBase64, personnel.getName(), null,
                "IDENTITY_CARD", personnel.getCertificateNo(), personnel.getPhone()
        );
        FaceRegistrationResponse response = faceClient.registerFace(request);

        FaceRecordEntity record = new FaceRecordEntity();
        record.setCollectionId(collectionId);
        record.setPersonnelId(personnelId);
        record.setFaceId(response.faceId());
        record.setName(personnel.getName());
        record.setImageBase64(imageBase64);
        faceRecordRepo.save(record);
        log.info("Registered face {} for personnel {}", response.faceId(), personnelId);
        return response;
    }

    @Transactional
    public void removeWorkerFace(Long personnelId) {
        var record = faceRecordRepo.findByPersonnelIdAndDeletedAtIsNull(personnelId);
        if (record.isEmpty()) return;
        var r = record.get();
        try {
            faceClient.deleteFace(r.getCollectionId(), r.getFaceId());
        } catch (EzvizApiException e) {
            log.warn("Failed to delete face on EZVIZ: {}", e.getMessage());
        }
        r.setDeletedAt(LocalDateTime.now());
        faceRecordRepo.save(r);
    }

    // ── Worker identification (1:N face search) ──

    public FaceSearchResponse identifyWorker(Long projectId, String imageBase64) {
        String collectionId = ensureCollection(projectId).collectionId();
        FaceSearchRequest request = new FaceSearchRequest(collectionId, imageBase64, 3, 0.4);
        FaceSearchResponse response = faceClient.searchFace(request);
        // Enrich results with names from our database
        List<FaceSearchResult> enriched = response.results().stream().map(r -> {
            String dbName = faceRecordRepo.findByFaceIdAndDeletedAtIsNull(r.faceId())
                    .map(rec -> {
                        if (rec.getPersonnelId() != null) {
                            return personnelRepo.findById(rec.getPersonnelId())
                                    .map(PersonnelEntity::getName)
                                    .orElse(rec.getName());
                        }
                        return rec.getName();
                    })
                    .orElse(r.name());
            return new FaceSearchResult(r.faceId(), dbName != null ? dbName : r.name(), r.similarity());
        }).toList();
        return new FaceSearchResponse(enriched, response.matched());
    }

    // ── Identity verification ──

    public IdentityCheckResponse verifyIdentity(String name, String certificateNo) {
        return faceClient.checkIdentity(new IdentityCheckRequest(name, certificateNo));
    }

    public IdentityPictureCheckResponse verifyIdentityWithFace(String name, String certificateNo, String imageBase64) {
        return faceClient.checkIdentityWithPicture(
                new IdentityPictureCheckRequest(name, certificateNo, imageBase64));
    }

    public List<FaceRecordResponse> listFaceRecords(Long projectId) {
        String collectionId = ensureCollection(projectId).collectionId();
        return faceRecordRepo.findByCollectionIdAndDeletedAtIsNull(collectionId)
                .stream()
                .map(r -> {
                    String personnelName = null;
                    if (r.getPersonnelId() != null) {
                        personnelName = personnelRepo.findById(r.getPersonnelId())
                                .map(PersonnelEntity::getName)
                                .orElse(null);
                    }
                    return new FaceRecordResponse(
                            r.getId(), r.getFaceId(), r.getPersonnelId(), r.getName(),
                            personnelName, r.getImageBase64(), r.getStatus(), r.getCreatedAt()
                    );
                })
                .toList();
    }

    // ── Face comparison ──

    public FaceCompareResponse compareFaces(String image1Base64, String image2Base64) {
        return faceClient.compareFaces(new FaceCompareRequest(image1Base64, image2Base64));
    }

    // ── Face detection ──

    public FaceDetectResult detectFace(String imageBase64) {
        return faceClient.detectFace(imageBase64);
    }
}
