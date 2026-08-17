package com.ezviz.aiot.safety.face.client;

import com.ezviz.aiot.safety.face.dto.*;

public interface EzvizFaceClient {

    FaceCollectionResponse createCollection(String collectionName, String collectionDesc);

    void deleteCollection(String collectionId);

    FaceRegistrationResponse registerFace(FaceRegistrationRequest request);

    void deleteFace(String collectionId, String faceId);

    void updateFace(String collectionId, String faceId, String name, String image);

    FaceSearchResponse searchFace(FaceSearchRequest request);

    FaceDetectResult detectFace(String image);

    FaceCompareResponse compareFaces(FaceCompareRequest request);

    IdentityCheckResponse checkIdentity(IdentityCheckRequest request);

    IdentityPictureCheckResponse checkIdentityWithPicture(IdentityPictureCheckRequest request);
}
