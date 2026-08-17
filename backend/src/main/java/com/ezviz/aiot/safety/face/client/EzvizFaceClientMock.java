package com.ezviz.aiot.safety.face.client;

import com.ezviz.aiot.safety.face.dto.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Primary;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
@Primary
@Profile("demo-face")
public class EzvizFaceClientMock implements EzvizFaceClient {

    private static final Logger log = LoggerFactory.getLogger(EzvizFaceClientMock.class);

    @Override
    public FaceCollectionResponse createCollection(String collectionName, String collectionDesc) {
        String id = "MOCK-COL-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        log.info("[MOCK] Created face collection: id={} name={}", id, collectionName);
        return new FaceCollectionResponse(id, collectionName, collectionDesc);
    }

    @Override
    public void deleteCollection(String collectionId) {
        log.info("[MOCK] Deleted face collection: {}", collectionId);
    }

    @Override
    public FaceRegistrationResponse registerFace(FaceRegistrationRequest request) {
        // Simulate two-step: detect then register
        String faceToken = "MOCK-FACETOKEN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        log.info("[MOCK] Detected faceToken={} for image ({} chars)", faceToken, request.image().length());
        log.info("[MOCK] Registered faceToken={} to setToken={} name={}", faceToken, request.collectionId(), request.name());
        return new FaceRegistrationResponse(faceToken);
    }

    @Override
    public void deleteFace(String collectionId, String faceId) {
        log.info("[MOCK] Deleted face: {} from collection {}", faceId, collectionId);
    }

    @Override
    public void updateFace(String collectionId, String faceId, String name, String image) {
        log.info("[MOCK] Updated face: {} name={}", faceId, name);
    }

    @Override
    public FaceSearchResponse searchFace(FaceSearchRequest request) {
        log.info("[MOCK] Searched face in collection={} topN={} threshold={}", request.collectionId(), request.topN(), request.threshold());
        return new FaceSearchResponse(
                List.of(
                        new FaceSearchResult("MOCK-FACE-001", "张三", 0.95),
                        new FaceSearchResult("MOCK-FACE-002", "李四", 0.82)
                ),
                true
        );
    }

    @Override
    public FaceDetectResult detectFace(String image) {
        log.info("[MOCK] Detected face in image ({} chars)", image.length());
        return new FaceDetectResult(1, 1920, 1080);
    }

    @Override
    public FaceCompareResponse compareFaces(FaceCompareRequest request) {
        log.info("[MOCK] Compared two face images");
        return new FaceCompareResponse(0.96, true);
    }

    @Override
    public IdentityCheckResponse checkIdentity(IdentityCheckRequest request) {
        log.info("[MOCK] Identity check: name={}", request.name());
        return new IdentityCheckResponse(true, "身份信息一致");
    }

    @Override
    public IdentityPictureCheckResponse checkIdentityWithPicture(IdentityPictureCheckRequest request) {
        log.info("[MOCK] Identity+face check: name={}", request.name());
        return new IdentityPictureCheckResponse(true, 0.93, "人证核验通过");
    }
}
