package com.ezviz.aiot.safety.face.dto;

import java.util.List;

public record FaceSearchResponse(List<FaceSearchResult> results, boolean matched) {
    public static FaceSearchResponse empty() {
        return new FaceSearchResponse(List.of(), false);
    }
}
