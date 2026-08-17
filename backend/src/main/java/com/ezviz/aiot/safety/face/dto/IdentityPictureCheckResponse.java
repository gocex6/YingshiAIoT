package com.ezviz.aiot.safety.face.dto;

public record IdentityPictureCheckResponse(boolean passed, double similarity, String message) {
}
