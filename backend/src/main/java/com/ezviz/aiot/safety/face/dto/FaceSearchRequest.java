package com.ezviz.aiot.safety.face.dto;

import jakarta.validation.constraints.NotBlank;

public record FaceSearchRequest(
        @NotBlank String collectionId,
        @NotBlank String image,
        int topN,
        double threshold
) {
    public FaceSearchRequest {
        if (topN <= 0) topN = 1;
        if (threshold <= 0) threshold = 0.7;
    }
}
